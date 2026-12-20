using Microsoft.IdentityModel.JsonWebTokens;
using Microsoft.IdentityModel.Tokens;
using Tuki.ServiceDefaults;

namespace Tuki.Tests.Support;

/// <summary>Firma tokens como lo haría Identity, para probar a quien los valida.</summary>
public static class TestTokens
{
    /// <summary>Clave que usan los servicios en los tests, en vez de la del .env de cada persona.</summary>
    public const string SigningKey = "clave-solo-para-tests-0123456789abcdef";

    public static string Create(JwtOptions jwt, Guid userId, Guid tenantId, TimeSpan? lifetime = null)
    {
        var now = DateTime.UtcNow;
        return new JsonWebTokenHandler().CreateToken(
            new SecurityTokenDescriptor
            {
                Issuer = jwt.Issuer,
                Audience = jwt.Audience,
                Claims = new Dictionary<string, object>
                {
                    [TukiClaims.Subject] = userId.ToString(),
                    [TukiClaims.TenantId] = tenantId.ToString(),
                    [TukiClaims.Email] = "prueba@tuki.test",
                },
                IssuedAt = now.AddHours(-2),
                NotBefore = now.AddHours(-2),
                Expires = now + (lifetime ?? TimeSpan.FromHours(1)),
                SigningCredentials = new SigningCredentials(jwt.CreateSigningKey(), SecurityAlgorithms.HmacSha256),
            }
        );
    }

    /// <summary>Un token con la forma correcta pero firmado con otra clave.</summary>
    public static string WithWrongKey(JwtOptions jwt) =>
        Create(
            new JwtOptions
            {
                Issuer = jwt.Issuer,
                Audience = jwt.Audience,
                SigningKey = "otra-clave-que-nadie-conoce-0123456789abcdef",
            },
            Guid.NewGuid(),
            Guid.NewGuid()
        );
}
