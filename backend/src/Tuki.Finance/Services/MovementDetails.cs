using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Un movimiento con lo que la app muestra en su fila, para no pedirlo aparte.</summary>
public sealed record MovementDetails(
    Guid Id,
    MovementType Type,
    long AmountCents,
    DateOnly Date,
    string? Note,
    Guid AccountId,
    string AccountName,
    Guid CategoryId,
    string CategoryName,
    string CategoryIcon,
    DateTimeOffset CreatedAt
)
{
    public static MovementDetails From(Movement movement, Account account, Category category) =>
        new(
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
            movement.CreatedAt
        );
}
