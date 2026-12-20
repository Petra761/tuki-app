using System.ComponentModel.DataAnnotations;

namespace Tuki.Finance.Api;

/// <summary>Esquema UpdateAccountRequest del contrato. No trae saldo inicial: ese no se edita.</summary>
public sealed class UpdateAccountRequest : AccountRequest
{
    /// <summary>Obligatorio: si la app lo olvida, recibe un error en vez de cambiarlo sin querer.</summary>
    [Required(ErrorMessage = "Falta indicar si la cuenta suma al saldo total.")]
    public bool? IncludeInTotal { get; init; }
}
