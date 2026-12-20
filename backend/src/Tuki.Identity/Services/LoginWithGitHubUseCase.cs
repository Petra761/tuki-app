namespace Tuki.Identity.Application;

/// <summary>Iniciar sesión con GitHub (TK-66).</summary>
public sealed class LoginWithGitHubUseCase(
    IGitHubCodeExchanger github,
    IUserRepository users,
    ITokenIssuer tokenIssuer,
    TimeProvider time
)
{
    /// <returns>La sesión, o nulo si GitHub rechazó el código o no hay un correo verificado.</returns>
    public async Task<Session?> ExecuteAsync(string code, string? redirectUri, CancellationToken cancellationToken) =>
        await ProviderSignIn.ExecuteAsync(
            await github.ExchangeAsync(code, redirectUri, cancellationToken),
            users,
            tokenIssuer,
            time,
            cancellationToken
        );
}
