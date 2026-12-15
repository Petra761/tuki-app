using Microsoft.AspNetCore.Mvc;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;
using Tuki.ServiceDefaults;

namespace Tuki.Finance.Api;

[ApiController]
[Route("api/v1/accounts")]
public sealed class AccountsController(ListAccountsUseCase listAccounts, CreateAccountUseCase createAccount)
    : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> List(CancellationToken cancellationToken)
    {
        var accounts = await listAccounts.ExecuteAsync(cancellationToken);
        return Ok(new AccountListResponse(accounts.Select(AccountResponse.From).ToList()));
    }

    [HttpPost]
    public async Task<IActionResult> Create(CreateAccountRequest request, CancellationToken cancellationToken)
    {
        // [ApiController] ya respondió 400 si falta el saldo o el tipo no es válido.
        var account = await createAccount.ExecuteAsync(
            request.Name,
            AccountKindCodes.FromCode(request.Kind),
            request.InitialBalanceCents!.Value,
            cancellationToken);

        return account is null
            ? this.ProblemWithCode(StatusCodes.Status409Conflict, ErrorCodes.DuplicateName,
                "Ya tienes una cuenta activa con ese nombre.")
            : StatusCode(StatusCodes.Status201Created, AccountResponse.From(account));
    }
}
