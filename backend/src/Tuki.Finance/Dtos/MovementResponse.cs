using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Esquema Movement del contrato.</summary>
public sealed record MovementResponse(
    Guid Id,
    string Type,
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
    public static MovementResponse From(MovementDetails movement) =>
        new(
            movement.Id,
            movement.Type.ToCode(),
            movement.AmountCents,
            movement.Date,
            movement.Note,
            movement.AccountId,
            movement.AccountName,
            movement.CategoryId,
            movement.CategoryName,
            movement.CategoryIcon,
            movement.CreatedAt
        );
}

/// <summary>Respuesta de GET /movements.</summary>
public sealed record MovementListResponse(IReadOnlyList<MovementResponse> Items);
