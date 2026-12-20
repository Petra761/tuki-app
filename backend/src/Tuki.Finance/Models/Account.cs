namespace Tuki.Finance.Domain;

/// <summary>Dónde guarda su dinero una persona, o quién le debe o a quién le debe.</summary>
public sealed class Account : ITenantOwned
{
    public const int NameMaxLength = 50;

    /// <summary>Bs 99.999.999,99. El saldo inicial va de este valor en negativo a este en positivo.</summary>
    public const long MaxAmountCents = 9_999_999_999;

    public Guid Id { get; init; }
    public Guid TenantId { get; init; }

    public required string Name
    {
        get;
        set
        {
            field = value.Trim();
            NormalizedName = field.ToUpperInvariant();
        }
    }

    /// <summary>Nombre para comparar: "Efectivo" y "efectivo" cuentan como el mismo.</summary>
    public string NormalizedName { get; private set; } = "";

    public AccountKind Kind { get; set; }

    /// <summary>Puede ser negativo: indica una deuda.</summary>
    public long InitialBalanceCents { get; init; }

    /// <summary>Si su saldo cuenta en el saldo total. Lo decide la persona.</summary>
    public bool IncludeInTotal { get; set; } = true;

    public DateTimeOffset CreatedAt { get; init; }

    /// <summary>Cuándo se archivó, o nulo si está activa.</summary>
    public DateTimeOffset? ArchivedAt { get; private set; }

    /// <summary>Si ya estaba archivada, conserva la fecha de la primera vez.</summary>
    public void Archive(DateTimeOffset now) => ArchivedAt ??= now;
}
