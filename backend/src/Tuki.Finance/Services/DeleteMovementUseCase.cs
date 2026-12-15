namespace Tuki.Finance.Application;

/// <summary>Eliminar un movimiento (TK-81). El saldo de su cuenta vuelve al valor que tendría sin él.</summary>
public sealed class DeleteMovementUseCase(IMovementRepository movements)
{
    /// <returns>Falso si no existe o es de otro tenant.</returns>
    public Task<bool> ExecuteAsync(Guid id, CancellationToken cancellationToken) =>
        movements.DeleteAsync(id, cancellationToken);
}
