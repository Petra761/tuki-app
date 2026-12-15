using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Movimientos del tenant de la sesión: nunca devuelve ni cuenta los de otro.</summary>
public interface IMovementRepository
{
    Task AddAsync(Movement movement, CancellationToken cancellationToken);

    /// <summary>Del día más reciente al más antiguo y, dentro del día, el último registrado primero.</summary>
    Task<IReadOnlyList<MovementDetails>> ListAsync(MovementFilter filter, CancellationToken cancellationToken);
}

/// <param name="From">Primer día incluido.</param>
/// <param name="To">Último día incluido.</param>
/// <param name="AccountId">Solo los de esa cuenta. Sin ella, no vienen los de cuentas archivadas.</param>
/// <param name="Type">Solo gastos o solo ingresos.</param>
/// <param name="Limit">Cuántos como máximo.</param>
public sealed record MovementFilter(DateOnly? From, DateOnly? To, Guid? AccountId, MovementType? Type, int Limit);
