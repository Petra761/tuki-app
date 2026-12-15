using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Reglas comunes a registrar y editar un movimiento.</summary>
public sealed class MovementRules(IAccountRepository accounts, ICategoryRepository categories, TimeProvider time)
{
    /// <summary>Las búsquedas son dentro del tenant: una cuenta o categoría de otro no aparece.</summary>
    public async Task<MovementCheck> CheckAsync(
        MovementType type,
        MovementData data,
        CancellationToken cancellationToken
    )
    {
        var account = await accounts.FindAsync(data.AccountId, cancellationToken);
        var category = await categories.FindAsync(data.CategoryId, cancellationToken);

        var errors = new List<MovementError>();
        if (data.Date > BoliviaCalendar.Today(time.GetUtcNow()))
        {
            errors.Add(MovementError.FutureDate);
        }

        if (account is null || account.ArchivedAt is not null)
        {
            errors.Add(MovementError.AccountNotAvailable);
        }

        if (category is null || category.Type != type)
        {
            errors.Add(MovementError.CategoryNotAvailable);
        }

        return new MovementCheck(account, category, errors);
    }
}

/// <summary>Lo que la persona escribe en el formulario, al registrar y al editar.</summary>
public sealed record MovementData(long AmountCents, DateOnly Date, string? Note, Guid AccountId, Guid CategoryId);

public enum MovementError
{
    FutureDate,

    /// <summary>La cuenta no existe, es de otro tenant o está archivada.</summary>
    AccountNotAvailable,

    /// <summary>La categoría no existe, es de otro tenant o es del otro tipo.</summary>
    CategoryNotAvailable,
}

/// <param name="Account">La cuenta elegida. No es nula si no hay errores.</param>
/// <param name="Category">La categoría elegida. No es nula si no hay errores.</param>
/// <param name="Errors">Todo lo que hay que corregir, para mostrarlo de una vez.</param>
public sealed record MovementCheck(Account? Account, Category? Category, IReadOnlyList<MovementError> Errors);

/// <summary>Cómo terminó registrar o editar un movimiento.</summary>
/// <param name="Movement">El movimiento guardado, o nulo si hubo errores.</param>
/// <param name="Errors">Todo lo que hay que corregir.</param>
public sealed record SaveMovementResult(MovementDetails? Movement, IReadOnlyList<MovementError> Errors);
