namespace Tuki.Finance.Application;

/// <summary>
/// Editar un movimiento (TK-80), con las mismas reglas que al registrar. El tipo no cambia. Si
/// cambia el monto o la cuenta, los saldos quedan bien solos porque se calculan.
/// </summary>
public sealed class UpdateMovementUseCase(MovementRules rules, IMovementRepository movements)
{
    /// <returns>Nulo si el movimiento no existe o es de otro tenant.</returns>
    public async Task<SaveMovementResult?> ExecuteAsync(
        Guid id, MovementData data, CancellationToken cancellationToken)
    {
        var movement = await movements.FindAsync(id, cancellationToken);
        if (movement is null)
        {
            return null;
        }

        var check = await rules.CheckAsync(movement.Type, data, cancellationToken);
        if (check.Errors.Count > 0)
        {
            return new SaveMovementResult(null, check.Errors);
        }

        movement.AmountCents = data.AmountCents;
        movement.Date = data.Date;
        movement.Note = data.Note;
        movement.AccountId = data.AccountId;
        movement.CategoryId = data.CategoryId;
        await movements.UpdateAsync(movement, cancellationToken);

        return new SaveMovementResult(MovementDetails.From(movement, check.Account!, check.Category!), []);
    }
}
