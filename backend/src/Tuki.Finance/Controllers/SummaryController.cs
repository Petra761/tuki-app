using Microsoft.AspNetCore.Mvc;
using Tuki.Finance.Application;

namespace Tuki.Finance.Api;

[ApiController]
[Route("api/v1/summary")]
public sealed class SummaryController(GetTotalBalanceUseCase getTotalBalance) : ControllerBase
{
    [HttpGet("balance")]
    public async Task<IActionResult> Balance(CancellationToken cancellationToken) =>
        Ok(new TotalBalanceResponse(await getTotalBalance.ExecuteAsync(cancellationToken)));
}
