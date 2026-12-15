using Microsoft.EntityFrameworkCore;
using Tuki.Identity.Application;
using Tuki.Identity.Domain;

namespace Tuki.Identity.Infrastructure;

/// <summary>
/// Dos tenants de demostración con un usuario cada uno (TK-31), para probar el login y que
/// ningún tenant ve los datos del otro (TK-67). Se puede correr muchas veces: no duplica nada.
/// Los datos están en backend/README.md.
/// </summary>
public sealed class DemoDataSeeder(IdentityContext db, IPasswordHasher passwordHasher, TimeProvider time)
{
    public const string Password = "Demo1234";

    public static readonly DemoUser Ana = new(
        TenantId: Guid.Parse("00000000-0000-0000-0000-0000000000a1"),
        TenantName: "Hogar Rojas",
        UserId: Guid.Parse("00000000-0000-0000-0000-0000000000b1"),
        Email: "ana@tuki.test",
        Name: "Ana Rojas"
    );

    public static readonly DemoUser Bruno = new(
        TenantId: Guid.Parse("00000000-0000-0000-0000-0000000000a2"),
        TenantName: "Hogar Vargas",
        UserId: Guid.Parse("00000000-0000-0000-0000-0000000000b2"),
        Email: "bruno@tuki.test",
        Name: "Bruno Vargas"
    );

    public async Task SeedAsync()
    {
        foreach (var demo in new[] { Ana, Bruno })
        {
            if (await db.Tenants.AnyAsync(t => t.Id == demo.TenantId))
            {
                continue;
            }

            var now = time.GetUtcNow();
            db.Tenants.Add(
                new Tenant
                {
                    Id = demo.TenantId,
                    Name = demo.TenantName,
                    CreatedAt = now,
                }
            );
            db.Users.Add(
                new User
                {
                    Id = demo.UserId,
                    TenantId = demo.TenantId,
                    Email = User.NormalizeEmail(demo.Email),
                    Name = demo.Name,
                    PasswordHash = passwordHasher.Hash(Password),
                    CreatedAt = now,
                }
            );
        }

        await db.SaveChangesAsync();
    }
}

public sealed record DemoUser(Guid TenantId, string TenantName, Guid UserId, string Email, string Name);
