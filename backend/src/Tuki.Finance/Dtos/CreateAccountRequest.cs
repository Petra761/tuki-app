using System.ComponentModel.DataAnnotations;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Esquema CreateAccountRequest del contrato.</summary>
public sealed class CreateAccountRequest
{
    /// <summary>Se recorta antes de validar: los espacios de los extremos no cuentan para el límite.</summary>
    [Required(ErrorMessage = "El nombre es obligatorio.")]
    [MaxLength(Account.NameMaxLength, ErrorMessage = "El nombre tiene hasta {1} caracteres.")]
    public string Name { get; init => field = value?.Trim() ?? ""; } = "";

    [Required(ErrorMessage = "El tipo es obligatorio.")]
    [AllowedValues(
        AccountKindCodes.Cash, AccountKindCodes.Card, AccountKindCodes.DigitalWallet, AccountKindCodes.Person,
        ErrorMessage = "El tipo debe ser cash, card, digital_wallet o person.")]
    public string Kind { get; init; } = "";

    /// <summary>Entero en centavos. Es anulable para distinguir un 0 de un campo que no llegó.</summary>
    [Required(ErrorMessage = "El saldo inicial es obligatorio.")]
    [Range(-Account.MaxAmountCents, Account.MaxAmountCents,
        ErrorMessage = "El saldo inicial supera el máximo de Bs 99.999.999,99.")]
    public long? InitialBalanceCents { get; init; }
}
