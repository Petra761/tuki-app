using Microsoft.AspNetCore.Mvc;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;
using Tuki.ServiceDefaults;

namespace Tuki.Finance.Api;

[ApiController]
[Route("api/v1/accounts")]
public sealed class AccountsController(
    ListAccountsUseCase listAccounts,
    CreateAccountUseCase createAccount,
    GetAccountUseCase getAccount,
    UpdateAccountUseCase updateAccount,
    ArchiveAccountUseCase archiveAccount
) : ControllerBase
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
            request.IncludeInTotal,
            cancellationToken
        );

        return account is null
            ? DuplicateName()
            : StatusCode(StatusCodes.Status201Created, AccountResponse.From(account));
    }

    [HttpGet("{accountId:guid}")]
    public async Task<IActionResult> Get(Guid accountId, CancellationToken cancellationToken)
    {
        var account = await getAccount.ExecuteAsync(accountId, cancellationToken);
        return account is null ? AccountNotFound() : Ok(AccountResponse.From(account));
    }

    [HttpPut("{accountId:guid}")]
    public async Task<IActionResult> Update(
        Guid accountId,
        UpdateAccountRequest request,
        CancellationToken cancellationToken
    )
    {
        var result = await updateAccount.ExecuteAsync(
            accountId,
            request.Name,
            AccountKindCodes.FromCode(request.Kind),
            request.IncludeInTotal!.Value,
            cancellationToken
        );

        return result.Status switch
        {
            UpdateStatus.NotFound => AccountNotFound(),
            UpdateStatus.DuplicateName => DuplicateName(),
            _ => Ok(AccountResponse.From(result.Value!)),
        };
    }

    [HttpPost("{accountId:guid}/archive")]
    public async Task<IActionResult> Archive(Guid accountId, CancellationToken cancellationToken) =>
        await archiveAccount.ExecuteAsync(accountId, cancellationToken) ? NoContent() : AccountNotFound();

    private ObjectResult AccountNotFound() =>
        this.ProblemWithCode(StatusCodes.Status404NotFound, ErrorCodes.NotFound, "No existe esa cuenta.");

    private ObjectResult DuplicateName() =>
        this.ProblemWithCode(
            StatusCodes.Status409Conflict,
            ErrorCodes.DuplicateName,
            "Ya tienes una cuenta activa con ese nombre."
        );
}
