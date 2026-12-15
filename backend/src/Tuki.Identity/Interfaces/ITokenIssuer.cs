using Tuki.Identity.Domain;

namespace Tuki.Identity.Application;

public interface ITokenIssuer
{
    IssuedToken Issue(User user);
}

/// <param name="AccessToken">JWT para la cabecera Authorization.</param>
/// <param name="ExpiresInSeconds">Segundos hasta que vence.</param>
public sealed record IssuedToken(string AccessToken, int ExpiresInSeconds);
