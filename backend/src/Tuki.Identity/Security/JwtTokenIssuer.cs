using Microsoft.Extensions.Options;
using Microsoft.IdentityModel.JsonWebTokens;
using Microsoft.IdentityModel.Tokens;
using Tuki.Identity.Application;
using Tuki.Identity.Domain;
using Tuki.ServiceDefaults;

namespace Tuki.Identity.Infrastructure;

/// <summary>Firma el JWT con los claims que fija el contrato: sub, tenant_id, email y name.</summary>
public sealed class JwtTokenIssuer(IOptions<JwtOptions> options, TimeProvider time) : ITokenIssuer
{
    private readonly JsonWebTokenHandler _handler = new();

    public IssuedToken Issue(User user)
    {
        var jwt = options.Value;
        var now = time.GetUtcNow().UtcDateTime;
        var lifetime = TimeSpan.FromDays(jwt.LifetimeDays);

        var claims = new Dictionary<string, object>
        {
            [TukiClaims.Subject] = user.Id.ToString(),
            [TukiClaims.TenantId] = user.TenantId.ToString(),
            [TukiClaims.Email] = user.Email,
        };
        if (user.Name is not null)
        {
            claims[TukiClaims.Name] = user.Name;
        }

        var token = _handler.CreateToken(
            new SecurityTokenDescriptor
            {
                Issuer = jwt.Issuer,
                Audience = jwt.Audience,
                Claims = claims,
                IssuedAt = now,
                NotBefore = now,
                Expires = now + lifetime,
                SigningCredentials = new SigningCredentials(jwt.CreateSigningKey(), SecurityAlgorithms.HmacSha256),
            }
        );

        return new IssuedToken(token, (int)lifetime.TotalSeconds);
    }
}
