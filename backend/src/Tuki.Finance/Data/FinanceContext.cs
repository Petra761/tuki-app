using Microsoft.EntityFrameworkCore;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Infrastructure;

public sealed class FinanceContext(DbContextOptions<FinanceContext> options, ITenantContext tenantContext)
    : DbContext(options)
{
    public const string Schema = "finance";
    public const string UniqueActiveNameIndex = "ux_accounts_tenant_id_normalized_name_active";
    public const string UniqueCategoryNameIndex = "ux_categories_tenant_id_type_normalized_name";

    public DbSet<Account> Accounts => Set<Account>();
    public DbSet<Category> Categories => Set<Category>();
    public DbSet<Movement> Movements => Set<Movement>();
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
            account
                .Property(a => a.Kind)
                .HasConversion(kind => kind.ToCode(), code => AccountKindCodes.FromCode(code))
                .HasMaxLength(20);

            // Dos cuentas activas no repiten nombre; una archivada deja el suyo libre.
            account
                .HasIndex(a => new { a.TenantId, a.NormalizedName })
                .IsUnique()
                .HasFilter("archived_at IS NULL")
                .HasDatabaseName(UniqueActiveNameIndex);

            account.HasQueryFilter(a => a.TenantId == CurrentTenantId);
        });

        modelBuilder.Entity<Category>(category =>
        {
            category.Property(c => c.Name).HasMaxLength(Category.NameMaxLength);
            category.Property(c => c.NormalizedName).HasMaxLength(Category.NameMaxLength);
            category.Property(c => c.Icon).HasMaxLength(Category.IconMaxLength);
            category
                .Property(c => c.Type)
                .HasConversion(type => type.ToCode(), code => MovementTypeCodes.FromCode(code))
                .HasMaxLength(20);

            // "Otros" puede estar en gastos y en ingresos, pero no dos veces en el mismo tipo.
            category
                .HasIndex(c => new
                {
                    c.TenantId,
                    c.Type,
                    c.NormalizedName,
                })
                .IsUnique()
                .HasDatabaseName(UniqueCategoryNameIndex);

            category.HasQueryFilter(c => c.TenantId == CurrentTenantId);
        });

        modelBuilder.Entity<Movement>(movement =>
        {
            movement.Property(m => m.Note).HasMaxLength(Movement.NoteMaxLength);
            movement
                .Property(m => m.Type)
                .HasConversion(type => type.ToCode(), code => MovementTypeCodes.FromCode(code))
                .HasMaxLength(20);

            // Restrict: ni una cuenta ni una categoría con movimientos se pueden borrar.
            movement.HasOne<Account>().WithMany().HasForeignKey(m => m.AccountId).OnDelete(DeleteBehavior.Restrict);
            movement.HasOne<Category>().WithMany().HasForeignKey(m => m.CategoryId).OnDelete(DeleteBehavior.Restrict);

            // Orden de la lista: por día y, dentro del día, por registro.
            movement.HasIndex(m => new
            {
                m.TenantId,
                m.Date,
                m.CreatedAt,
            });

            movement.HasQueryFilter(m => m.TenantId == CurrentTenantId);
        });

        modelBuilder.Entity<TenantSeed>(seed =>
        {
            seed.HasKey(s => s.TenantId);
            seed.Property(s => s.TenantId).ValueGeneratedNever();
            seed.HasQueryFilter(s => s.TenantId == CurrentTenantId);
        });
    }
}
