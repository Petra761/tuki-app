using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using Tuki.ServiceDefaults;

namespace Tuki.Identity.Infrastructure;

public static class IdentityDatabase
{
    /// <summary>PostgreSQL, nombres en snake_case (tenant_id) y todo dentro del esquema identity.</summary>
    public static void Configure(DbContextOptionsBuilder options, string? connectionString) =>
        options
            .UseNpgsql(PostgresConnectionString.Normalize(connectionString), npgsql =>
                npgsql.MigrationsHistoryTable("__ef_migrations_history", IdentityContext.Schema)
            )
            .UseSnakeCaseNamingConvention();

    /// <summary>Aplica las migraciones pendientes y, si se pide, carga los datos de demostración.</summary>
    public static async Task PrepareAsync(IServiceProvider services, bool seedDemoData)
    {
        await using var scope = services.CreateAsyncScope();
        await scope.ServiceProvider.GetRequiredService<IdentityContext>().Database.MigrateAsync();

        if (seedDemoData)
        {
            await scope.ServiceProvider.GetRequiredService<DemoDataSeeder>().SeedAsync();
        }
    }
}
