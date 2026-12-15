namespace Tuki.Identity.Domain;

public sealed class User : ITenantOwned
{
    public const string FreePlan = "free";

    public Guid Id { get; init; }
    public Guid TenantId { get; init; }

    /// <summary>Siempre normalizado con <see cref="NormalizeEmail"/>.</summary>
    public required string Email { get; init; }

    /// <summary>Nombre, si la persona lo dio al registrarse o lo da su proveedor de acceso.</summary>
    public string? Name { get; init; }

    /// <summary>Hash de la contraseña. Es nulo si la persona solo entra con Google.</summary>
    public string? PasswordHash { get; set; }

    public string Plan { get; init; } = FreePlan;
    public DateTimeOffset CreatedAt { get; init; }

    /// <summary>El correo se compara sin espacios y en minúsculas.</summary>
    public static string NormalizeEmail(string email) => email.Trim().ToLowerInvariant();
}
