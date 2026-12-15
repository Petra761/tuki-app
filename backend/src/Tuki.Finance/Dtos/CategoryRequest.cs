using System.ComponentModel.DataAnnotations;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Lo que se valida igual al crear y al editar una categoría.</summary>
public abstract class CategoryRequest
{
    /// <summary>Se recorta antes de validar: los espacios de los extremos no cuentan para el límite.</summary>
    [Required(ErrorMessage = "El nombre es obligatorio.")]
    [MaxLength(Category.NameMaxLength, ErrorMessage = "El nombre tiene hasta {1} caracteres.")]
    public string Name
    {
        get;
        init => field = value?.Trim() ?? "";
    } = "";

    /// <summary>Solo se valida la forma: qué íconos se ofrecen lo decide la app.</summary>
    [Required(ErrorMessage = "El ícono es obligatorio.")]
    [MaxLength(Category.IconMaxLength, ErrorMessage = "El ícono tiene hasta {1} caracteres.")]
    [RegularExpression(
        "[a-z0-9]+(-[a-z0-9]+)*",
        ErrorMessage = "El ícono debe ser un nombre de Tabler, como shopping-bag."
    )]
    public string Icon { get; init; } = "";
}
