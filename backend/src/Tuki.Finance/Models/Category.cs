namespace Tuki.Finance.Domain;

/// <summary>Con qué se clasifica un gasto o un ingreso.</summary>
public sealed class Category : ITenantOwned
{
    public const int NameMaxLength = 30;
    public const int IconMaxLength = 50;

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

    /// <summary>Nombre para comparar: "Comida" y "comida" cuentan como el mismo.</summary>
    public string NormalizedName { get; private set; } = "";

    /// <summary>No cambia: sus movimientos pasarían de gasto a ingreso, o al revés.</summary>
    public MovementType Type { get; init; }

    /// <summary>Nombre del ícono de Tabler que dibuja la app, como "shopping-bag".</summary>
    public required string Icon { get; set; }

    public DateTimeOffset CreatedAt { get; init; }
}
