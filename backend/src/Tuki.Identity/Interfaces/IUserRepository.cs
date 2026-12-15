using Tuki.Identity.Domain;

namespace Tuki.Identity.Application;

public interface IUserRepository
{
    /// <summary>
    /// Busca en todos los tenants, porque al iniciar sesión todavía no se sabe a cuál pertenece
    /// la persona. Es la única búsqueda que se salta el filtro por tenant.
    /// </summary>
    Task<User?> FindByEmailForLoginAsync(string normalizedEmail, CancellationToken cancellationToken);

    /// <summary>Busca solo dentro del tenant de la sesión.</summary>
    Task<User?> FindByIdAsync(Guid id, CancellationToken cancellationToken);
}
