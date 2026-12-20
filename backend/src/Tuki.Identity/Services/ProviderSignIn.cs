using Tuki.Identity.Domain;

namespace Tuki.Identity.Application;

/// <summary>
/// Entrada con un proveedor externo (Google, GitHub): la primera vez crea el usuario y su tenant;
/// si el correo ya existe, entra a esa cuenta.
/// </summary>
internal static class ProviderSignIn
{
    /// <returns>La sesión, o nulo si no hay identidad o el proveedor no verificó el correo.</returns>
    public static async Task<Session?> ExecuteAsync(
        ProviderIdentity? identity,
        IUserRepository users,
        ITokenIssuer tokenIssuer,
        TimeProvider time,
        CancellationToken cancellationToken
    )
    {
        // Sin correo verificado cualquiera podría reclamar la cuenta de otra persona.
        if (identity is null || !identity.EmailVerified)
        {
            return null;
        }

        var email = User.NormalizeEmail(identity.Email);
        var user = await users.FindByEmailForLoginAsync(email, cancellationToken);

        if (user is null)
        {
            var (tenant, newUser) = NewAccount.Create(email, identity.Name, null, time.GetUtcNow());
            user = await users.AddWithTenantAsync(tenant, newUser, cancellationToken)
                ? newUser
                // Otra petición lo creó a la vez: se entra a esa cuenta.
                : await users.FindByEmailForLoginAsync(email, cancellationToken);
        }

        if (user is null)
        {
            return null;
        }

        var token = tokenIssuer.Issue(user);
        return new Session(token.AccessToken, token.ExpiresInSeconds, UserProfile.From(user));
    }
}
