using System.ComponentModel.DataAnnotations;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Lo que comparten registrar y editar un movimiento.</summary>
public abstract class MovementRequest
{
    /// <summary>Entero en centavos, con signo.</summary>
    [Required(ErrorMessage = "El monto es obligatorio.")]
    [DeniedValues(0L, ErrorMessage = "El monto no puede ser 0.")]
    [Range(
        -Account.MaxAmountCents,
        Account.MaxAmountCents,
        ErrorMessage = "El monto supera el máximo de Bs 99.999.999,99."
    )]
    public long? AmountCents { get; init; }

    [Required(ErrorMessage = "La fecha es obligatoria.")]
    public DateOnly? Date { get; init; }

    /// <summary>Se recorta; si queda vacía, es como no escribirla.</summary>
    [MaxLength(Movement.NoteMaxLength, ErrorMessage = "La nota tiene hasta {1} caracteres.")]
    public string? Note
    {
        get;
        init => field = string.IsNullOrWhiteSpace(value) ? null : value.Trim();
    }

    [Required(ErrorMessage = "La cuenta es obligatoria.")]
    public Guid? AccountId { get; init; }

    [Required(ErrorMessage = "La categoría es obligatoria.")]
    public Guid? CategoryId { get; init; }

    /// <summary>Solo después de validar: [ApiController] ya respondió 400 si falta un obligatorio.</summary>
    public MovementData ToData() => new(AmountCents!.Value, Date!.Value, Note, AccountId!.Value, CategoryId!.Value);
}
