using System.Text;
using Microsoft.IdentityModel.Tokens;

namespace Tuki.ServiceDefaults;

/// <summary>
/// Configuración del JWT, en la sección <c>Jwt</c>. Identity firma los tokens con ella y el
/// Gateway, Identity y Finance los validan con la misma clave.
/// </summary>
public sealed class JwtOptions
{
    public const string SectionName = "Jwt";

    /// <summary>Prefijo de la clave de ejemplo de backend/.env.example. Fuera de desarrollo se rechaza.</summary>
    public const string DevelopmentKeyPrefix = "solo-desarrollo";

    public string Issuer { get; set; } = "";
    public string Audience { get; set; } = "";

    /// <summary>Clave HMAC de al menos 32 bytes. Llega por Jwt__SigningKey: en local, desde backend/.env.</summary>
    public string SigningKey { get; set; } = "";

    /// <summary>Días de validez del token. No hay token de renovación: al vencer se vuelve a iniciar sesión.</summary>
    public int LifetimeDays { get; set; } = 7;

    public SymmetricSecurityKey CreateSigningKey() => new(Encoding.UTF8.GetBytes(SigningKey));

    /// <summary>Falla al arrancar si la configuración no sirve, en vez de fallar en cada petición.</summary>
    public void Validate(bool isDevelopment)
    {
        if (string.IsNullOrWhiteSpace(Issuer) || string.IsNullOrWhiteSpace(Audience))
        {
            throw new InvalidOperationException("Faltan Jwt:Issuer o Jwt:Audience en la configuración.");
        }

        if (Encoding.UTF8.GetByteCount(SigningKey) < 32)
        {
            throw new InvalidOperationException(
                "Jwt:SigningKey falta o tiene menos de 32 bytes. En local, copia backend/.env.example como backend/.env."
            );
        }

        if (!isDevelopment && SigningKey.StartsWith(DevelopmentKeyPrefix, StringComparison.Ordinal))
        {
            throw new InvalidOperationException(
                "La clave de desarrollo no se puede usar fuera de desarrollo. Define Jwt__SigningKey."
            );
        }

        if (LifetimeDays <= 0)
        {
            throw new InvalidOperationException("Jwt:LifetimeDays debe ser mayor que cero.");
        }
    }
}
