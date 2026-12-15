namespace Tuki.Identity.Application;

/// <summary>
/// Tenant y usuario de la sesión, sacados del JWT. Nunca de un parámetro ni de una cabecera.
/// Leerlos sin sesión lanza un error en vez de devolver un valor vacío.
/// </summary>
public interface ITenantContext
{
    Guid TenantId { get; }
    Guid UserId { get; }
}
