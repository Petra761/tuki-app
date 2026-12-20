namespace Tuki.Identity.Application;

/// <summary>Iniciar sesión con Google (TK-62).</summary>
public sealed class LoginWithGoogleUseCase(
    IGoogleTokenValidator google,
    IUserRepository users,
    ITokenIssuer tokenIssuer,
    TimeProvider time
)
{
    /// <returns>La sesión, o nulo si Google no validó el token o no verificó el correo.</returns>
    public async Task<Session?> ExecuteAsync(string idToken, CancellationToken cancellationToken) =>
        await ProviderSignIn.ExecuteAsync(
            await google.ValidateAsync(idToken, cancellationToken),
            users,
            tokenIssuer,
            time,
            cancellationToken
        );
}
