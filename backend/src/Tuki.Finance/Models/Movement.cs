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
    public long AmountCents { get; init; }

    /// <summary>Día del movimiento, sin hora. Nunca es futuro.</summary>
    public DateOnly Date { get; init; }

    public string? Note { get; init; }
    public Guid AccountId { get; init; }
    public Guid CategoryId { get; init; }
    public DateTimeOffset CreatedAt { get; init; }
}
