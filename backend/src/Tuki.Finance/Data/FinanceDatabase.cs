using Microsoft.EntityFrameworkCore;
using Tuki.ServiceDefaults;

namespace Tuki.Finance.Infrastructure;

public static class FinanceDatabase
{
    /// <summary>PostgreSQL, nombres en snake_case (tenant_id) y todo dentro del esquema finance.</summary>
    public static void Configure(DbContextOptionsBuilder options, string? connectionString)
    {
        if (string.IsNullOrWhiteSpace(connectionString))
        {
            throw new InvalidOperationException(
                "Falta ConnectionStrings__Finance. En local va en backend/.env: copia la línea de backend/.env.example."
            );
        }

        options
            .UseNpgsql(PostgresConnectionString.Normalize(connectionString), npgsql =>
                npgsql.MigrationsHistoryTable("__ef_migrations_history", FinanceContext.Schema)
            )
            .UseSnakeCaseNamingConvention();
    }

    /// <summary>Aplica las migraciones pendientes.</summary>
    public static async Task PrepareAsync(IServiceProvider services)
    {
        await using var scope = services.CreateAsyncScope();
        await scope.ServiceProvider.GetRequiredService<FinanceContext>().Database.MigrateAsync();
    }
}
