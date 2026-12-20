using Tuki.Identity.Domain;

namespace Tuki.Identity.Application;

/// <summary>
/// Iniciar sesión con Google (TK-62). La primera vez crea el usuario y su tenant; si el correo
/// ya existe, entra a esa cuenta.
/// </summary>
public sealed class LoginWithGoogleUseCase(
    IGoogleTokenValidator google,
    IUserRepository users,
    ITokenIssuer tokenIssuer,
    TimeProvider time
)
{
    /// <returns>La sesión, o nulo si Google no validó el token o no verificó el correo.</returns>
    public async Task<Session?> ExecuteAsync(string idToken, CancellationToken cancellationToken)
    {
        var identity = await google.ValidateAsync(idToken, cancellationToken);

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
            if (await users.AddWithTenantAsync(tenant, newUser, cancellationToken))
            {
                user = newUser;
            }
            else
            {
                // Otra petición lo creó a la vez: se entra a esa cuenta.
                user = await users.FindByEmailForLoginAsync(email, cancellationToken);
            }
        }

        if (user is null)
        {
            return null;
        }

        var token = tokenIssuer.Issue(user);
        return new Session(token.AccessToken, token.ExpiresInSeconds, UserProfile.From(user));
    }
}
