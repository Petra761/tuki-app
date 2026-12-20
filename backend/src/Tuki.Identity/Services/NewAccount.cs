using Tuki.Identity.Domain;

namespace Tuki.Identity.Application;

/// <summary>Arma el tenant y el usuario de una persona que entra por primera vez.</summary>
internal static class NewAccount
{
    private const int MaxNameLength = 50;

    public static (Tenant Tenant, User User) Create(
        string email,
        string? name,
        string? passwordHash,
        DateTimeOffset now
    )
    {
        var cleanName = string.IsNullOrWhiteSpace(name) ? null : Truncate(name.Trim(), MaxNameLength);
        var tenant = new Tenant
        {
            Id = Guid.NewGuid(),
            Name = $"Hogar de {cleanName ?? email[..email.IndexOf('@')]}",
            CreatedAt = now,
        };
        var user = new User
        {
            Id = Guid.NewGuid(),
            TenantId = tenant.Id,
            Email = email,
            Name = cleanName,
            PasswordHash = passwordHash,
            CreatedAt = now,
        };

        return (tenant, user);
    }

    private static string Truncate(string value, int max) => value.Length <= max ? value : value[..max];
}
