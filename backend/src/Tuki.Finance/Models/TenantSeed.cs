namespace Tuki.Finance.Domain;

/// <summary>
/// Hasta qué versión de los datos semilla recibió un tenant, para no volver a crearlos aunque
/// después los cambie, los archive o los elimine.
/// </summary>
public sealed class TenantSeed : ITenantOwned
{
    /// <summary>Versión 1: cuentas (TK-35).</summary>
    public const int AccountsVersion = 1;

    /// <summary>Versión 2: categorías (TK-34).</summary>
    public const int CategoriesVersion = 2;

    public const int CurrentVersion = CategoriesVersion;

    public Guid TenantId { get; init; }
    public int Version { get; init; }
    public DateTimeOffset SeededAt { get; init; }
}
