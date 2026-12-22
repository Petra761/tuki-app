using System.ComponentModel.DataAnnotations;
using Tuki.Finance.Application;

namespace Tuki.Finance.Api;

/// <summary>Foto completa del tenant devuelta por GET /sync y al final de POST /sync.</summary>
public sealed record SyncSnapshotResponse(
    DateTimeOffset ServerTime,
    IReadOnlyList<AccountResponse> Accounts,
    IReadOnlyList<CategoryResponse> Categories,
    IReadOnlyList<MovementResponse> Movements
)
{
    public static SyncSnapshotResponse From(SyncSnapshot snapshot) =>
        new(
            snapshot.ServerTime,
            snapshot.Accounts.Select(AccountResponse.From).ToList(),
            snapshot.Categories.Select(CategoryResponse.From).ToList(),
            snapshot.Movements.Select(MovementResponse.From).ToList()
        );
}

public sealed record SyncBatchRequest([Required] IReadOnlyList<SyncOperationRequest> Operations);

public sealed record SyncOperationRequest(
    [Required] Guid OperationId,
    [Required] [AllowedValues("account", "category", "movement")] string EntityType,
    [Required] [AllowedValues("create", "update", "delete", "archive")] string Action,
    [Required] Guid EntityId,
    string? Name = null,
    string? Kind = null,
    long? InitialBalanceCents = null,
    bool? IncludeInTotal = null,
    string? Type = null,
    string? Icon = null,
    long? AmountCents = null,
    DateOnly? Date = null,
    string? Note = null,
    Guid? AccountId = null,
    Guid? CategoryId = null
)
{
    public SyncOperationInput ToInput() =>
        new(
            OperationId,
            ParseEntity(EntityType),
            ParseAction(Action),
            EntityId,
            Name,
            Kind,
            InitialBalanceCents,
            IncludeInTotal,
            Type,
            Icon,
            AmountCents,
            Date,
            Note,
            AccountId,
            CategoryId
        );

    private static SyncEntityType ParseEntity(string code) =>
        code switch
        {
            "account" => SyncEntityType.Account,
            "category" => SyncEntityType.Category,
            "movement" => SyncEntityType.Movement,
            _ => throw new ArgumentOutOfRangeException(nameof(code), code, "Entidad desconocida."),
        };

    private static SyncAction ParseAction(string code) =>
        code switch
        {
            "create" => SyncAction.Create,
            "update" => SyncAction.Update,
            "delete" => SyncAction.Delete,
            "archive" => SyncAction.Archive,
            _ => throw new ArgumentOutOfRangeException(nameof(code), code, "Acción desconocida."),
        };
}

public sealed record SyncOperationResultResponse(
    Guid OperationId,
    Guid EntityId,
    string Status,
    string? ErrorCode,
    string? Message
)
{
    public static SyncOperationResultResponse From(SyncOperationOutcome outcome) =>
        new(
            outcome.OperationId,
            outcome.EntityId,
            outcome.Status switch
            {
                SyncOperationStatus.Applied => "applied",
                SyncOperationStatus.Conflict => "conflict",
                SyncOperationStatus.NotFound => "not_found",
                _ => "invalid",
            },
            outcome.ErrorCode,
            outcome.Message
        );
}

public sealed record SyncBatchResponse(
    IReadOnlyList<SyncOperationResultResponse> Results,
    SyncSnapshotResponse Snapshot
)
{
    public static SyncBatchResponse From(SyncBatchOutcome outcome) =>
        new(
            outcome.Results.Select(SyncOperationResultResponse.From).ToList(),
            SyncSnapshotResponse.From(outcome.Snapshot)
        );
}
