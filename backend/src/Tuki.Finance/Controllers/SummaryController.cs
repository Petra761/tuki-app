using Microsoft.AspNetCore.Mvc;
using Tuki.Finance.Application;

namespace Tuki.Finance.Api;

[ApiController]
[Route("api/v1/summary")]
public sealed class SummaryController(GetTotalBalanceUseCase getTotalBalance, GetMonthSummaryUseCase getMonthSummary)
    : ControllerBase
{
    [HttpGet("balance")]
    public async Task<IActionResult> Balance(CancellationToken cancellationToken) =>
        Ok(new TotalBalanceResponse(await getTotalBalance.ExecuteAsync(cancellationToken)));

    [HttpGet("month")]
    public async Task<IActionResult> Month(
        [FromQuery] MonthSummaryRequest request,
        CancellationToken cancellationToken
    ) =>
        Ok(
            MonthSummaryResponse.From(
                await getMonthSummary.ExecuteAsync(request.ToFirstDay(), request.AccountId, cancellationToken)
            )
        );
}
