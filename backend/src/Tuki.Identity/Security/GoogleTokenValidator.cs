using Google.Apis.Auth;
using Tuki.Identity.Application;

namespace Tuki.Identity.Infrastructure;

/// <summary>
/// Valida con Google el ID token que envía la app: firma, vencimiento y que fue emitido para
/// el cliente de Tuki (<c>Google:ClientId</c>). Nunca se confía en datos sin validar.
/// </summary>
public sealed class GoogleTokenValidator(IConfiguration configuration, ILogger<GoogleTokenValidator> logger)
    : IGoogleTokenValidator
{
    public async Task<ProviderIdentity?> ValidateAsync(string idToken, CancellationToken cancellationToken)
    {
        var clientId = configuration["Google:ClientId"];
        if (string.IsNullOrWhiteSpace(clientId))
        {
            logger.LogWarning("Google:ClientId no está configurado: no se puede validar ningún token de Google.");
            return null;
        }

        try
        {
            var payload = await GoogleJsonWebSignature.ValidateAsync(
                idToken,
                new GoogleJsonWebSignature.ValidationSettings { Audience = [clientId] }
            );

            return string.IsNullOrWhiteSpace(payload.Email)
                ? null
                : new ProviderIdentity(payload.Email, payload.EmailVerified, payload.Name);
        }
        catch (InvalidJwtException)
        {
            return null;
        }
    }
}
