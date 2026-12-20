using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Mvc;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>
/// Filtros de GET /movements. Todos son opcionales. El nombre explícito es el que sale en los errores.
/// </summary>
public sealed class ListMovementsRequest : IValidatableObject
{
    private const int MaxLimit = 500;

    [FromQuery(Name = "from")]
    public DateOnly? From { get; init; }

    [FromQuery(Name = "to")]
    public DateOnly? To { get; init; }

    [FromQuery(Name = "accountId")]
    public Guid? AccountId { get; init; }

    [FromQuery(Name = "type")]
    [AllowedValues(
        null,
        MovementTypeCodes.Expense,
        MovementTypeCodes.Income,
        ErrorMessage = "El tipo debe ser expense o income."
    )]
    public string? Type { get; init; }

    [FromQuery(Name = "limit")]
    [Range(1, MaxLimit, ErrorMessage = "El límite va de {1} a {2}.")]
    public int Limit { get; init; } = MaxLimit;

    public MovementFilter ToFilter() =>
        new(From, To, AccountId, Type is null ? null : MovementTypeCodes.FromCode(Type), Limit);

    public IEnumerable<ValidationResult> Validate(ValidationContext validationContext)
    {
        if (From > To)
        {
            yield return new ValidationResult("El último día no puede ser anterior al primero.", ["to"]);
        }
    }
}
