using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>
/// Registrar un gasto (TK-76) o un ingreso (TK-77). El saldo de la cuenta no se guarda: se
/// calcula con sus movimientos, así que cambia solo (TK-79).
/// </summary>
public sealed class CreateMovementUseCase(
    ITenantContext session,
    MovementRules rules,
    IMovementRepository movements,
    TimeProvider time
)
{
    public async Task<SaveMovementResult> ExecuteAsync(
        MovementType type,
        MovementData data,
        CancellationToken cancellationToken
    )
    {
        var check = await rules.CheckAsync(type, data, cancellationToken);
        if (check.Errors.Count > 0)
        {
            return new SaveMovementResult(null, check.Errors);
        }

        var now = time.GetUtcNow();
        var movement = new Movement
        {
            Id = Guid.CreateVersion7(now),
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

        return new SaveMovementResult(MovementDetails.From(movement, check.Account!, check.Category!), []);
    }
}
