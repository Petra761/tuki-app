using System.ComponentModel.DataAnnotations;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Esquema CreateCategoryRequest del contrato.</summary>
public sealed class CreateCategoryRequest : CategoryRequest
{
    [Required(ErrorMessage = "El tipo es obligatorio.")]
    [AllowedValues(
        MovementTypeCodes.Expense,
        MovementTypeCodes.Income,
        ErrorMessage = "El tipo debe ser expense o income."
    )]
    public string Type { get; init; } = "";
}
