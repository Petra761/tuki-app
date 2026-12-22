using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

public enum SyncEntityType
{
    Account,
    Category,
    Movement,
}

public enum SyncAction
{
    Create,
    Update,
    Delete,
    Archive,
}

public enum SyncOperationStatus
{
    Applied,
    Conflict,
    NotFound,
    Invalid,
}

public sealed record SyncOperationInput(
    Guid OperationId,
    SyncEntityType EntityType,
    SyncAction Action,
    Guid EntityId,
    string? Name,
    string? Kind,
    long? InitialBalanceCents,
    bool? IncludeInTotal,
    string? Type,
    string? Icon,
    long? AmountCents,
    DateOnly? Date,
    string? Note,
    Guid? AccountId,
    Guid? CategoryId
);

public sealed record SyncOperationOutcome(
    Guid OperationId,
    Guid EntityId,
    SyncOperationStatus Status,
    string? ErrorCode = null,
    string? Message = null
);

public sealed record SyncBatchOutcome(IReadOnlyList<SyncOperationOutcome> Results, SyncSnapshot Snapshot);

/// <summary>
/// Aplica un lote de cambios offline en orden (cuentas, categorías, movimientos).
/// Las creaciones son idempotentes por EntityId para evitar duplicados al reintentar.
/// </summary>
public sealed class ApplySyncBatchUseCase(
    ITenantContext session,
    ITenantSeeder seeder,
    IAccountRepository accounts,
    ICategoryRepository categories,
    IMovementRepository movements,
    MovementRules rules,
    GetSyncSnapshotUseCase getSnapshot,
    TimeProvider time
)
{
    public async Task<SyncBatchOutcome> ExecuteAsync(
        IReadOnlyList<SyncOperationInput> operations,
        CancellationToken cancellationToken
    )
    {
        await seeder.EnsureSeededAsync(cancellationToken);

        var ordered = operations
            .Select((op, index) => (op, index))
            .OrderBy(item => EntityOrder(item.op.EntityType))
            .ThenBy(item => item.index)
            .Select(item => item.op)
            .ToList();

        var results = new List<SyncOperationOutcome>(ordered.Count);
        foreach (var operation in ordered)
        {
            var outcome = operation.EntityType switch
            {
                SyncEntityType.Account => await ApplyAccountAsync(operation, cancellationToken),
                SyncEntityType.Category => await ApplyCategoryAsync(operation, cancellationToken),
                SyncEntityType.Movement => await ApplyMovementAsync(operation, cancellationToken),
                _ => Invalid(operation, "Entidad de sincronización no soportada."),
            };
            results.Add(outcome);
        }

        var snapshot = await getSnapshot.ExecuteAsync(cancellationToken);
        return new SyncBatchOutcome(results, snapshot);
    }

    private static int EntityOrder(SyncEntityType entityType) =>
        entityType switch
        {
            SyncEntityType.Account => 0,
            SyncEntityType.Category => 1,
            SyncEntityType.Movement => 2,
            _ => 3,
        };

    private async Task<SyncOperationOutcome> ApplyAccountAsync(
        SyncOperationInput op,
        CancellationToken cancellationToken
    )
    {
        var now = time.GetUtcNow();
        switch (op.Action)
        {
            case SyncAction.Create:
            {
                // Idempotencia: si ya existe en el tenant, se considera aplicada.
                if (await accounts.FindAsync(op.EntityId, cancellationToken) is not null)
                {
                    return Applied(op);
                }

                var name = op.Name?.Trim() ?? "";
                if (
                    name.Length is 0 or > Account.NameMaxLength
                    || !TryParseAccountKind(op.Kind, out var kind)
                    || op.InitialBalanceCents is null
                    || Math.Abs(op.InitialBalanceCents.Value) > Account.MaxAmountCents
                )
                {
                    return Invalid(op, "Datos de cuenta inválidos.");
                }

                var account = new Account
                {
                    Id = op.EntityId,
                    TenantId = session.TenantId,
                    Name = name,
                    Kind = kind,
                    InitialBalanceCents = op.InitialBalanceCents.Value,
                    IncludeInTotal = op.IncludeInTotal ?? true,
                    CreatedAt = now,
                };

                return await accounts.TryAddAsync(account, cancellationToken)
                    ? Applied(op)
                    : Conflict(op, "duplicate_name", "Ya existe una cuenta activa con ese nombre.");
            }

            case SyncAction.Update:
            {
                var account = await accounts.FindAsync(op.EntityId, cancellationToken);
                if (account is null)
                {
                    return NotFound(op, "No existe esa cuenta.");
                }

                var name = op.Name?.Trim() ?? "";
                if (
                    name.Length is 0 or > Account.NameMaxLength
                    || !TryParseAccountKind(op.Kind, out var kind)
                    || op.IncludeInTotal is null
                )
                {
                    return Invalid(op, "Datos de cuenta inválidos.");
                }

                account.Name = name;
                account.Kind = kind;
                account.IncludeInTotal = op.IncludeInTotal.Value;

                return await accounts.TryUpdateAsync(account, cancellationToken)
                    ? Applied(op)
                    : Conflict(op, "duplicate_name", "Ya existe una cuenta activa con ese nombre.");
            }

            case SyncAction.Archive:
            {
                var account = await accounts.FindAsync(op.EntityId, cancellationToken);
                if (account is null)
                {
                    return NotFound(op, "No existe esa cuenta.");
                }

                account.Archive(now);
                await accounts.TryUpdateAsync(account, cancellationToken);
                return Applied(op);
            }

            default:
                return Invalid(op, "Acción no soportada para cuenta.");
        }
    }

    private async Task<SyncOperationOutcome> ApplyCategoryAsync(
        SyncOperationInput op,
        CancellationToken cancellationToken
    )
    {
        var now = time.GetUtcNow();
        switch (op.Action)
        {
            case SyncAction.Create:
            {
                if (await categories.FindAsync(op.EntityId, cancellationToken) is not null)
                {
                    return Applied(op);
                }

                var name = op.Name?.Trim() ?? "";
                var icon = op.Icon?.Trim() ?? "";
                if (
                    name.Length is 0 or > Category.NameMaxLength
                    || icon.Length is 0 or > Category.IconMaxLength
                    || !TryParseMovementType(op.Type, out var type)
                )
                {
                    return Invalid(op, "Datos de categoría inválidos.");
                }

                var category = new Category
                {
                    Id = op.EntityId,
                    TenantId = session.TenantId,
                    Name = name,
                    Type = type,
                    Icon = icon,
                    CreatedAt = now,
                };

                return await categories.TryAddAsync(category, cancellationToken)
                    ? Applied(op)
                    : Conflict(op, "duplicate_name", "Ya existe una categoría de ese tipo con ese nombre.");
            }

            case SyncAction.Update:
            {
                var category = await categories.FindAsync(op.EntityId, cancellationToken);
                if (category is null)
                {
                    return NotFound(op, "No existe esa categoría.");
                }

                var name = op.Name?.Trim() ?? "";
                var icon = op.Icon?.Trim() ?? "";
                if (name.Length is 0 or > Category.NameMaxLength || icon.Length is 0 or > Category.IconMaxLength)
                {
                    return Invalid(op, "Datos de categoría inválidos.");
                }

                category.Name = name;
                category.Icon = icon;

                return await categories.TryUpdateAsync(category, cancellationToken)
                    ? Applied(op)
                    : Conflict(op, "duplicate_name", "Ya existe una categoría de ese tipo con ese nombre.");
            }

            case SyncAction.Delete:
            {
                var category = await categories.FindAsync(op.EntityId, cancellationToken);
                if (category is null)
                {
                    // Idempotente si ya fue borrada.
                    return Applied(op);
                }

                var usage = await movements.CountInCategoryAsync(op.EntityId, cancellationToken);
                if (usage > 0)
                {
                    return Conflict(op, "category_in_use", $"La categoría tiene {usage} movimientos.");
                }

                await categories.DeleteAsync(op.EntityId, cancellationToken);
                return Applied(op);
            }

            default:
                return Invalid(op, "Acción no soportada para categoría.");
        }
    }

    private async Task<SyncOperationOutcome> ApplyMovementAsync(
        SyncOperationInput op,
        CancellationToken cancellationToken
    )
    {
        var now = time.GetUtcNow();
        switch (op.Action)
        {
            case SyncAction.Create:
            {
                if (await movements.FindAsync(op.EntityId, cancellationToken) is not null)
                {
                    return Applied(op);
                }

                if (
                    !TryParseMovementType(op.Type, out var type)
                    || op.AmountCents is null or 0
                    || op.Date is null
                    || op.AccountId is null
                    || op.CategoryId is null
                )
                {
                    return Invalid(op, "Datos de movimiento inválidos.");
                }

                var data = new MovementData(
                    op.AmountCents.Value,
                    op.Date.Value,
                    NormalizeNote(op.Note),
                    op.AccountId.Value,
                    op.CategoryId.Value
                );
                if (
                    Math.Abs(data.AmountCents) > Account.MaxAmountCents
                    || (data.Note?.Length ?? 0) > Movement.NoteMaxLength
                )
                {
                    return Invalid(op, "Datos de movimiento fuera de rango.");
                }

                var check = await rules.CheckAsync(type, data, cancellationToken);
                if (check.Errors.Count > 0)
                {
                    return Invalid(op, FormatMovementErrors(check.Errors));
                }

                var movement = new Movement
                {
                    Id = op.EntityId,
                    TenantId = session.TenantId,
                    Type = type,
                    AmountCents = data.AmountCents,
                    Date = data.Date,
                    Note = data.Note,
                    AccountId = data.AccountId,
                    CategoryId = data.CategoryId,
                    CreatedAt = now,
                };
                await movements.AddAsync(movement, cancellationToken);
                return Applied(op);
            }

            case SyncAction.Update:
            {
                var movement = await movements.FindAsync(op.EntityId, cancellationToken);
                if (movement is null)
                {
                    return NotFound(op, "No existe ese movimiento.");
                }

                if (op.AmountCents is null or 0 || op.Date is null || op.AccountId is null || op.CategoryId is null)
                {
                    return Invalid(op, "Datos de movimiento inválidos.");
                }

                var data = new MovementData(
                    op.AmountCents.Value,
                    op.Date.Value,
                    NormalizeNote(op.Note),
                    op.AccountId.Value,
                    op.CategoryId.Value
                );
                if (
                    Math.Abs(data.AmountCents) > Account.MaxAmountCents
                    || (data.Note?.Length ?? 0) > Movement.NoteMaxLength
                )
                {
                    return Invalid(op, "Datos de movimiento fuera de rango.");
                }

                var check = await rules.CheckAsync(movement.Type, data, cancellationToken);
                if (check.Errors.Count > 0)
                {
                    return Invalid(op, FormatMovementErrors(check.Errors));
                }

                movement.AmountCents = data.AmountCents;
                movement.Date = data.Date;
                movement.Note = data.Note;
                movement.AccountId = data.AccountId;
                movement.CategoryId = data.CategoryId;
                await movements.UpdateAsync(movement, cancellationToken);
                return Applied(op);
            }

            case SyncAction.Delete:
            {
                await movements.DeleteAsync(op.EntityId, cancellationToken);
                return Applied(op);
            }

            default:
                return Invalid(op, "Acción no soportada para movimiento.");
        }
    }

    private static string? NormalizeNote(string? note)
    {
        var trimmed = note?.Trim();
        return string.IsNullOrEmpty(trimmed) ? null : trimmed;
    }

    private static string FormatMovementErrors(IReadOnlyList<MovementError> errors) =>
        string.Join(
            " ",
            errors.Select(error =>
                error switch
                {
                    MovementError.FutureDate => "La fecha no puede ser futura.",
                    MovementError.AccountNotAvailable => "La cuenta no está disponible.",
                    MovementError.CategoryNotAvailable => "La categoría no está disponible.",
                    _ => "Movimiento inválido.",
                }
            )
        );

    private static bool TryParseAccountKind(string? code, out AccountKind kind)
    {
        switch (code)
        {
            case AccountKindCodes.Cash:
                kind = AccountKind.Cash;
                return true;
            case AccountKindCodes.Card:
                kind = AccountKind.Card;
                return true;
            case AccountKindCodes.DigitalWallet:
                kind = AccountKind.DigitalWallet;
                return true;
            case AccountKindCodes.Person:
                kind = AccountKind.Person;
                return true;
            default:
                kind = default;
                return false;
        }
    }

    private static bool TryParseMovementType(string? code, out MovementType type)
    {
        switch (code)
        {
            case MovementTypeCodes.Expense:
                type = MovementType.Expense;
                return true;
            case MovementTypeCodes.Income:
                type = MovementType.Income;
                return true;
            default:
                type = default;
                return false;
        }
    }

    private static SyncOperationOutcome Applied(SyncOperationInput op) =>
        new(op.OperationId, op.EntityId, SyncOperationStatus.Applied);

    private static SyncOperationOutcome NotFound(SyncOperationInput op, string message) =>
        new(op.OperationId, op.EntityId, SyncOperationStatus.NotFound, "not_found", message);

    private static SyncOperationOutcome Conflict(SyncOperationInput op, string code, string message) =>
        new(op.OperationId, op.EntityId, SyncOperationStatus.Conflict, code, message);

    private static SyncOperationOutcome Invalid(SyncOperationInput op, string message) =>
        new(op.OperationId, op.EntityId, SyncOperationStatus.Invalid, "validation_error", message);
}
