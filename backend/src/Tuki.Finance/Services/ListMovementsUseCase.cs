namespace Tuki.Finance.Application;

/// <summary>Ver mis movimientos de un día o un mes (TK-78), o los últimos (TK-83).</summary>
public sealed class ListMovementsUseCase(IMovementRepository movements)
{
    public Task<IReadOnlyList<MovementDetails>> ExecuteAsync(
        MovementFilter filter,
        CancellationToken cancellationToken
    ) => movements.ListAsync(filter, cancellationToken);
}
