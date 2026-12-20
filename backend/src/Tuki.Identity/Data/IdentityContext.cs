using Microsoft.EntityFrameworkCore;
using Tuki.Identity.Application;
using Tuki.Identity.Domain;

namespace Tuki.Identity.Infrastructure;

public sealed class IdentityContext(DbContextOptions<IdentityContext> options, ITenantContext tenantContext)
    : DbContext(options)
{
    public const string Schema = "identity";

    public DbSet<Tenant> Tenants => Set<Tenant>();
    public DbSet<User> Users => Set<User>();

    /// <summary>
    /// EF Core lo lee en cada consulta, así que cada petición filtra por su propio tenant.
    /// Solo se evalúa si la consulta usa el filtro: el login lo salta y no necesita sesión.
    /// </summary>
    private Guid CurrentTenantId => tenantContext.TenantId;

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.HasDefaultSchema(Schema);

        modelBuilder.Entity<Tenant>(tenant =>
        {
            tenant.Property(t => t.Name).HasMaxLength(100);
        });

        modelBuilder.Entity<User>(user =>
        {
            user.HasIndex(u => u.Email).IsUnique();
            user.Property(u => u.Email).HasMaxLength(254);
            user.Property(u => u.Name).HasMaxLength(50);
            user.Property(u => u.Plan).HasMaxLength(20);
            user.HasOne<Tenant>().WithMany().HasForeignKey(u => u.TenantId);

            // Filtro global de tenant (TK-30): toda consulta de usuarios queda en el tenant de la sesión.
            user.HasQueryFilter(u => u.TenantId == CurrentTenantId);
        });
    }
}
