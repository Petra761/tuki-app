using System.ComponentModel.DataAnnotations;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Lo que se valida igual al crear y al editar una cuenta.</summary>
public abstract class AccountRequest
{
    /// <summary>Se recorta antes de validar: los espacios de los extremos no cuentan para el límite.</summary>
    [Required(ErrorMessage = "El nombre es obligatorio.")]
    [MaxLength(Account.NameMaxLength, ErrorMessage = "El nombre tiene hasta {1} caracteres.")]
    public string Name
    {
        get;
        init => field = value?.Trim() ?? "";
    } = "";

    [Required(ErrorMessage = "El tipo es obligatorio.")]
    [AllowedValues(
        AccountKindCodes.Cash,
        AccountKindCodes.Card,
        AccountKindCodes.DigitalWallet,
        AccountKindCodes.Person,
        ErrorMessage = "El tipo debe ser cash, card, digital_wallet o person."
    )]
    public string Kind { get; init; } = "";
}
