using Tuki.Identity.Domain;

namespace Tuki.Identity.Application;

/// <summary>Iniciar sesión con correo y contraseña (TK-62).</summary>
public sealed class LoginUseCase(IUserRepository users, IPasswordHasher passwordHasher, ITokenIssuer tokenIssuer)
{
    /// <returns>La sesión, o nulo si el correo o la contraseña no son correctos.</returns>
    public async Task<Session?> ExecuteAsync(string email, string password, CancellationToken cancellationToken)
    {
        var user = await users.FindByEmailForLoginAsync(User.NormalizeEmail(email), cancellationToken);

        // Mismo resultado si el correo no existe o la contraseña falla: no se revela cuál fue.
        if (user?.PasswordHash is null || !passwordHasher.Verify(user.PasswordHash, password))
        {
            return null;
        }

        var token = tokenIssuer.Issue(user);
        return new Session(token.AccessToken, token.ExpiresInSeconds, UserProfile.From(user));
    }
}
