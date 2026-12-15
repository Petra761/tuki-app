using System.ComponentModel.DataAnnotations;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Esquema CreateAccountRequest del contrato.</summary>
public sealed class CreateAccountRequest : AccountRequest
{
    /// <summary>Entero en centavos. Es anulable para distinguir un 0 de un campo que no llegó.</summary>
    [Required(ErrorMessage = "El saldo inicial es obligatorio.")]
    [Range(
        -Account.MaxAmountCents,
        Account.MaxAmountCents,
        ErrorMessage = "El saldo inicial supera el máximo de Bs 99.999.999,99."
    )]
    public long? InitialBalanceCents { get; init; }

    public bool IncludeInTotal { get; init; } = true;
}
