extern alias finance;

using finance::Tuki.Finance.Application;
using finance::Tuki.Finance.Infrastructure;
using Microsoft.EntityFrameworkCore;
using Npgsql;
using Tuki.Tests.Support;

namespace Tuki.Tests.Finance;

/// <summary>Un tenant que ya usaba Finance antes de que existieran las categorías.</summary>
[Collection(PostgresCollection.Name)]
public sealed class SeedUpgradeTests(PostgresFixture postgres)
{
    [Fact]
    public async Task A_tenant_seeded_before_categories_receives_them_without_repeating_its_accounts()
    {
        var session = new FixedSession();
        var options = new DbContextOptionsBuilder<FinanceContext>();
        // Base aparte: hay que partir del esquema viejo, y la compartida ya tiene el último.
        FinanceDatabase.Configure(options, new NpgsqlConnectionStringBuilder(postgres.ConnectionString)
        {
            Database = $"upgrade_{Guid.NewGuid():N}",
        }.ConnectionString);
        await using var db = new FinanceContext(options.Options, session);

        await db.Database.MigrateAsync("InitialFinance");
        await db.Database.ExecuteSqlAsync(
            $"INSERT INTO finance.tenant_seeds (tenant_id, seeded_at) VALUES ({session.TenantId}, now())");
        await db.Database.MigrateAsync();

        var seeder = new TenantSeeder(db, session, TimeProvider.System);
        await seeder.EnsureSeededAsync(default);
        await seeder.EnsureSeededAsync(default);

        Assert.Equal(12, await db.Categories.CountAsync());
        Assert.Equal(0, await db.Accounts.CountAsync());
        await db.Database.EnsureDeletedAsync();
    }

    private sealed class FixedSession : ITenantContext
    {
        public Guid TenantId { get; } = Guid.NewGuid();
        public Guid UserId => Guid.Empty;
    }
}
