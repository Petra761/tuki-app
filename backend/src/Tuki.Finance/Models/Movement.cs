namespace Tuki.Finance.Domain;

/// <summary>Un gasto o un ingreso en una cuenta.</summary>
public sealed class Movement : ITenantOwned
{
    public const int NoteMaxLength = 100;

    public Guid Id { get; init; }
    public Guid TenantId { get; init; }
    public MovementType Type { get; init; }

    /// <summary>
    /// Tal como se registró, con signo y nunca cero. Un gasto negativo es un reembolso y un
    /// ingreso negativo, una devolución.
    /// </summary>
    public long AmountCents { get; set; }

    /// <summary>Día del movimiento, sin hora. Nunca es futuro.</summary>
    public DateOnly Date { get; set; }

    public string? Note { get; set; }
    public Guid AccountId { get; set; }
    public Guid CategoryId { get; set; }
    public DateTimeOffset CreatedAt { get; init; }
}
