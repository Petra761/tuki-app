using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>
/// Registrar un gasto (TK-76) o un ingreso (TK-77). El saldo de la cuenta no se guarda: se
/// calcula con sus movimientos, así que cambia solo (TK-79).
/// </summary>
public sealed class CreateMovementUseCase(
    ITenantContext session,
    IAccountRepository accounts,
    ICategoryRepository categories,
    IMovementRepository movements,
    TimeProvider time)
{
    public async Task<CreateMovementResult> ExecuteAsync(NewMovement data, CancellationToken cancellationToken)
    {
        // Las búsquedas son dentro del tenant: una cuenta o categoría de otro no aparece.
        var now = time.GetUtcNow();
        var account = await accounts.FindAsync(data.AccountId, cancellationToken);
        var category = await categories.FindAsync(data.CategoryId, cancellationToken);

        var errors = new List<MovementError>();
        if (data.Date > BoliviaCalendar.Today(now))
        {
            errors.Add(MovementError.FutureDate);
        }

        if (account is null || account.ArchivedAt is not null)
        {
            errors.Add(MovementError.AccountNotAvailable);
        }

        if (category is null || category.Type != data.Type)
        {
            errors.Add(MovementError.CategoryNotAvailable);
        }

        if (errors.Count > 0)
        {
            return new CreateMovementResult(null, errors);
        }

        var movement = new Movement
        {
            Id = Guid.CreateVersion7(now),
            TenantId = session.TenantId,
            Type = data.Type,
            AmountCents = data.AmountCents,
            Date = data.Date,
            Note = data.Note,
            AccountId = account!.Id,
            CategoryId = category!.Id,
            CreatedAt = now,
        };
        await movements.AddAsync(movement, cancellationToken);

        return new CreateMovementResult(
            new MovementDetails(
                movement.Id,
                movement.Type,
                movement.AmountCents,
                movement.Date,
                movement.Note,
                account.Id,
                account.Name,
                category.Id,
                category.Name,
                category.Icon,
                movement.CreatedAt),
            errors);
    }
}

public sealed record NewMovement(
    MovementType Type, long AmountCents, DateOnly Date, string? Note, Guid AccountId, Guid CategoryId);

public enum MovementError
{
    FutureDate,

    /// <summary>La cuenta no existe, es de otro tenant o está archivada.</summary>
    AccountNotAvailable,

    /// <summary>La categoría no existe, es de otro tenant o es del otro tipo.</summary>
    CategoryNotAvailable,
}

/// <param name="Movement">El movimiento registrado, o nulo si hubo errores.</param>
/// <param name="Errors">Todo lo que hay que corregir, para mostrarlo de una vez.</param>
public sealed record CreateMovementResult(MovementDetails? Movement, IReadOnlyList<MovementError> Errors);
