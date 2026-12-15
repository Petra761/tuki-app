using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Movimientos del tenant de la sesión: nunca devuelve ni cuenta los de otro.</summary>
public interface IMovementRepository
{
    Task AddAsync(Movement movement, CancellationToken cancellationToken);

    /// <summary>Para editarlo. Nulo si no existe o es de otro tenant.</summary>
    Task<Movement?> FindAsync(Guid id, CancellationToken cancellationToken);

    /// <summary>Para mostrarlo, con su cuenta y su categoría. Nulo si no existe o es de otro tenant.</summary>
    Task<MovementDetails?> FindDetailsAsync(Guid id, CancellationToken cancellationToken);

    Task UpdateAsync(Movement movement, CancellationToken cancellationToken);

    /// <returns>Falso si no existe o es de otro tenant.</returns>
    Task<bool> DeleteAsync(Guid id, CancellationToken cancellationToken);

    /// <summary>Del día más reciente al más antiguo y, dentro del día, el último registrado primero.</summary>
    Task<IReadOnlyList<MovementDetails>> ListAsync(MovementFilter filter, CancellationToken cancellationToken);

    /// <summary>Ingresos menos gastos de una cuenta, en centavos. Cero si no tiene movimientos.</summary>
    Task<long> GetNetCentsAsync(Guid accountId, CancellationToken cancellationToken);

    /// <summary>Lo mismo para todas las cuentas. Las que no tienen movimientos no aparecen.</summary>
    Task<IReadOnlyDictionary<Guid, long>> GetNetCentsByAccountAsync(CancellationToken cancellationToken);

    /// <summary>Todos los de una categoría, también los de cuentas archivadas.</summary>
    Task<int> CountInCategoryAsync(Guid categoryId, CancellationToken cancellationToken);

    /// <summary>
    /// Cuántos tiene cada categoría desde un día, sin los de cuentas archivadas. Las que no
    /// tienen no aparecen.
    /// </summary>
    Task<IReadOnlyDictionary<Guid, int>> CountByCategorySinceAsync(
        DateOnly firstDay,
        CancellationToken cancellationToken
    );

    /// <summary>
    /// Suma de cada categoría entre dos días, incluidos. Sin cuenta, no entran los de cuentas
    /// archivadas. Las categorías sin movimientos no aparecen.
    /// </summary>
    Task<IReadOnlyList<CategoryTotal>> GetTotalsByCategoryAsync(
        DateOnly firstDay,
        DateOnly lastDay,
        Guid? accountId,
        CancellationToken cancellationToken
    );
}

/// <param name="From">Primer día incluido.</param>
/// <param name="To">Último día incluido.</param>
/// <param name="AccountId">Solo los de esa cuenta. Sin ella, no vienen los de cuentas archivadas.</param>
/// <param name="Type">Solo gastos o solo ingresos.</param>
/// <param name="Limit">Cuántos como máximo.</param>
public sealed record MovementFilter(DateOnly? From, DateOnly? To, Guid? AccountId, MovementType? Type, int Limit);
