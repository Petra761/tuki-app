using Microsoft.AspNetCore.Mvc;
using Tuki.Finance.Application;

namespace Tuki.Finance.Api;

[ApiController]
[Route("api/v1/sync")]
public sealed class SyncController(GetSyncSnapshotUseCase getSnapshot, ApplySyncBatchUseCase applyBatch)
    : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> Snapshot(CancellationToken cancellationToken)
    {
        var snapshot = await getSnapshot.ExecuteAsync(cancellationToken);
        return Ok(SyncSnapshotResponse.From(snapshot));
    }

    [HttpPost]
    public async Task<IActionResult> Apply(SyncBatchRequest request, CancellationToken cancellationToken)
    {
        var outcome = await applyBatch.ExecuteAsync(
            request.Operations.Select(operation => operation.ToInput()).ToList(),
            cancellationToken
        );
        return Ok(SyncBatchResponse.From(outcome));
    }
}
