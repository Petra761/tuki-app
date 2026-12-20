using Tuki.Identity.Domain;

namespace Tuki.Identity.Application;

/// <summary>Registrarse con correo y contraseña (TK-62). Crea el usuario y su tenant.</summary>
public sealed class RegisterUseCase(
    IUserRepository users,
    IPasswordHasher passwordHasher,
    ITokenIssuer tokenIssuer,
    TimeProvider time
)
{
    /// <returns>La sesión ya iniciada, o nulo si el correo ya está registrado.</returns>
    public async Task<Session?> ExecuteAsync(
        string name,
        string email,
        string password,
        CancellationToken cancellationToken
    )
    {
        var normalizedEmail = User.NormalizeEmail(email);
        if (await users.FindByEmailForLoginAsync(normalizedEmail, cancellationToken) is not null)
        {
            return null;
        }

        var (tenant, user) = NewAccount.Create(normalizedEmail, name, passwordHasher.Hash(password), time.GetUtcNow());
        if (!await users.AddWithTenantAsync(tenant, user, cancellationToken))
        {
            return null;
        }

        var token = tokenIssuer.Issue(user);
        return new Session(token.AccessToken, token.ExpiresInSeconds, UserProfile.From(user));
    }
}
