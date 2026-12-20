extern alias finance;

using finance::Tuki.Finance.Application;
using finance::Tuki.Finance.Infrastructure;
using Microsoft.EntityFrameworkCore;
using Npgsql;
using Tuki.Tests.Support;

namespace Tuki.Tests.Finance;

/// <summary>
/// Actualizar una base que ya tiene datos. Cada test usa una base aparte, porque parte de un
/// esquema viejo y la compartida ya tiene el último.
/// </summary>
[Collection(PostgresCollection.Name)]
public sealed class MigrationUpgradeTests : IAsyncLifetime
{
    private readonly FixedSession _session = new();
    private readonly FinanceContext _db;

    public MigrationUpgradeTests(PostgresFixture postgres)
    {
        var options = new DbContextOptionsBuilder<FinanceContext>();
        FinanceDatabase.Configure(
            options,
            new NpgsqlConnectionStringBuilder(postgres.ConnectionString)
            {
                Database = $"upgrade_{Guid.NewGuid():N}",
            }.ConnectionString
        );
        _db = new FinanceContext(options.Options, _session);
    }

    public Task InitializeAsync() => Task.CompletedTask;

    public async Task DisposeAsync()
    {
        await _db.Database.EnsureDeletedAsync();
        await _db.DisposeAsync();
    }

    [Fact]
    public async Task A_tenant_seeded_before_categories_receives_them_without_repeating_its_accounts()
    {
        await _db.Database.MigrateAsync("InitialFinance");
        await _db.Database.ExecuteSqlAsync(
            $"INSERT INTO finance.tenant_seeds (tenant_id, seeded_at) VALUES ({_session.TenantId}, now())"
        );
        await _db.Database.MigrateAsync();

        var seeder = new TenantSeeder(_db, _session, TimeProvider.System);
        await seeder.EnsureSeededAsync(default);
        await seeder.EnsureSeededAsync(default);

        Assert.Equal(12, await _db.Categories.CountAsync());
        Assert.Equal(0, await _db.Accounts.CountAsync());
    }

    [Fact]
    public async Task Accounts_created_before_include_in_total_keep_counting()
    {
        await _db.Database.MigrateAsync("AddCategories");
        await _db.Database.ExecuteSqlAsync(
            $"""
            INSERT INTO finance.accounts (id, tenant_id, name, normalized_name, kind, initial_balance_cents, created_at)
            VALUES ({Guid.NewGuid()}, {_session.TenantId}, 'Ahorros', 'AHORROS', 'cash', 100, now())
            """
        );
        await _db.Database.MigrateAsync();

        Assert.True((await _db.Accounts.SingleAsync()).IncludeInTotal);
    }

    private sealed class FixedSession : ITenantContext
    {
        public Guid TenantId { get; } = Guid.NewGuid();
        public Guid UserId => Guid.Empty;
    }
}
