using Microsoft.EntityFrameworkCore;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Infrastructure;

public sealed class FinanceContext(DbContextOptions<FinanceContext> options, ITenantContext tenantContext)
    : DbContext(options)
{
    public const string Schema = "finance";
    public const string UniqueActiveNameIndex = "ux_accounts_tenant_id_normalized_name_active";

    public DbSet<Account> Accounts => Set<Account>();
    public DbSet<TenantSeed> TenantSeeds => Set<TenantSeed>();

    /// <summary>EF Core lo lee en cada consulta, así que cada petición filtra por su propio tenant.</summary>
    private Guid CurrentTenantId => tenantContext.TenantId;

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.HasDefaultSchema(Schema);

        // Toda tabla de Finance lleva el filtro global de tenant (TK-30). Un test lo comprueba.
        modelBuilder.Entity<Account>(account =>
        {
            account.Property(a => a.Name).HasMaxLength(Account.NameMaxLength);
            account.Property(a => a.NormalizedName).HasMaxLength(Account.NameMaxLength);
            account.Property(a => a.Kind)
                .HasConversion(kind => kind.ToCode(), code => AccountKindCodes.FromCode(code))
                .HasMaxLength(20);

            // Dos cuentas activas no repiten nombre; una archivada deja el suyo libre.
            account.HasIndex(a => new { a.TenantId, a.NormalizedName })
                .IsUnique()
                .HasFilter("archived_at IS NULL")
                .HasDatabaseName(UniqueActiveNameIndex);

            account.HasQueryFilter(a => a.TenantId == CurrentTenantId);
        });

        modelBuilder.Entity<TenantSeed>(seed =>
        {
            seed.HasKey(s => s.TenantId);
            seed.Property(s => s.TenantId).ValueGeneratedNever();
            seed.HasQueryFilter(s => s.TenantId == CurrentTenantId);
        });
    }
}
