namespace Tuki.Finance.Domain;

/// <summary>
/// Marca que un tenant ya recibió sus datos semilla, para no volver a crearlos aunque
/// después los cambie o los archive.
/// </summary>
public sealed class TenantSeed : ITenantOwned
{
    public Guid TenantId { get; init; }
    public DateTimeOffset SeededAt { get; init; }
}
