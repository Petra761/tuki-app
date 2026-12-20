extern alias identity;

using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using Tuki.Tests.Support;
using DemoDataSeeder = identity::Tuki.Identity.Infrastructure.DemoDataSeeder;
using IdentityContext = identity::Tuki.Identity.Infrastructure.IdentityContext;
using IdentityDatabase = identity::Tuki.Identity.Infrastructure.IdentityDatabase;
using ITenantContext = identity::Tuki.Identity.Application.ITenantContext;

namespace Tuki.Tests.Identity;

/// <summary>El filtro global de EF Core (TK-30): cada tenant solo ve sus filas.</summary>
[Collection(PostgresCollection.Name)]
public sealed class TenantFilterTests(PostgresFixture postgres) : IAsyncLifetime
{
    private IdentityFactory _factory = null!;

    public Task InitializeAsync()
    {
        _factory = new IdentityFactory(postgres);
        _ = _factory.Services; // Arranca Identity: aplica las migraciones y los datos demo.
        return Task.CompletedTask;
    }

    public async Task DisposeAsync() => await _factory.DisposeAsync();

    private IdentityContext ContextFor(Guid tenantId)
    {
        var options = new DbContextOptionsBuilder<IdentityContext>();
        IdentityDatabase.Configure(options, postgres.ConnectionString);
        return new IdentityContext(options.Options, new FixedTenant(tenantId));
    }

    [Fact]
    public async Task Each_tenant_sees_only_its_own_users()
    {
        await using var ana = ContextFor(DemoDataSeeder.Ana.TenantId);
        await using var bruno = ContextFor(DemoDataSeeder.Bruno.TenantId);

        Assert.Equal([DemoDataSeeder.Ana.UserId], await ana.Users.Select(u => u.Id).ToListAsync());
        Assert.Equal([DemoDataSeeder.Bruno.UserId], await bruno.Users.Select(u => u.Id).ToListAsync());
    }

    [Fact]
    public async Task Searching_by_id_does_not_cross_tenants()
    {
        await using var ana = ContextFor(DemoDataSeeder.Ana.TenantId);

        Assert.Null(await ana.Users.SingleOrDefaultAsync(u => u.Id == DemoDataSeeder.Bruno.UserId));
    }

    [Fact]
    public async Task Seeding_again_does_not_duplicate_the_demo_data()
    {
        await using var scope = _factory.Services.CreateAsyncScope();
        await scope.ServiceProvider.GetRequiredService<DemoDataSeeder>().SeedAsync();

        await using var any = ContextFor(DemoDataSeeder.Ana.TenantId);
        Assert.Equal(2, await any.Users.IgnoreQueryFilters().CountAsync());
        Assert.Equal(2, await any.Tenants.CountAsync());
    }

    private sealed class FixedTenant(Guid tenantId) : ITenantContext
    {
        public Guid TenantId => tenantId;
        public Guid UserId => Guid.Empty;
    }
}
