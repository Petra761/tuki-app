namespace Tuki.Identity.Domain;

/// <summary>Espacio de datos de una persona o familia. Todo dato de negocio pertenece a uno.</summary>
public sealed class Tenant
{
    public Guid Id { get; init; }
    public required string Name { get; init; }
    public DateTimeOffset CreatedAt { get; init; }
}
