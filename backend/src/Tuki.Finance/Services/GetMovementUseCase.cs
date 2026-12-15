namespace Tuki.Finance.Application;

/// <summary>Ver un movimiento, también si su cuenta está archivada.</summary>
public sealed class GetMovementUseCase(IMovementRepository movements)
{
    /// <returns>El movimiento, o nulo si no existe o es de otro tenant.</returns>
    public Task<MovementDetails?> ExecuteAsync(Guid id, CancellationToken cancellationToken) =>
        movements.FindDetailsAsync(id, cancellationToken);
}
