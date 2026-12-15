extern alias finance;

using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Options;
using Tuki.ServiceDefaults;
using Tuki.Tests.Support;
using FinanceContext = finance::Tuki.Finance.Infrastructure.FinanceContext;
using FinanceDatabase = finance::Tuki.Finance.Infrastructure.FinanceDatabase;
using FinanceProgram = finance::Program;
using ITenantContext = finance::Tuki.Finance.Application.ITenantContext;

namespace Tuki.Tests.Finance;

/// <summary>Finance en memoria, con su base en el PostgreSQL de Testcontainers.</summary>
public sealed class FinanceFactory(PostgresFixture postgres) : WebApplicationFactory<FinanceProgram>
{
    public JwtOptions Jwt => Services.GetRequiredService<IOptions<JwtOptions>>().Value;

    protected override void ConfigureWebHost(IWebHostBuilder builder)
    {
        builder.UseEnvironment("Development");
        builder.UseSetting("DotEnv:Enabled", "false");
        builder.UseSetting("Jwt:SigningKey", TestTokens.SigningKey);
        builder.UseSetting("ConnectionStrings:Finance", postgres.ConnectionString);
    }

    /// <summary>Cliente con la sesión de una persona del tenant dado.</summary>
    public HttpClient CreateClientFor(Guid tenantId)
    {
        var client = CreateClient();
        client.DefaultRequestHeaders.Authorization =
            new("Bearer", TestTokens.Create(Jwt, Guid.NewGuid(), tenantId));
        return client;
    }

    /// <summary>Acceso directo a la base, como si la sesión fuera del tenant dado.</summary>
    public FinanceContext CreateContextFor(Guid tenantId)
    {
        _ = Services; // Arranca Finance: aplica las migraciones.
        var options = new DbContextOptionsBuilder<FinanceContext>();
        FinanceDatabase.Configure(options, postgres.ConnectionString);
        return new FinanceContext(options.Options, new FixedTenant(tenantId));
    }

    private sealed class FixedTenant(Guid tenantId) : ITenantContext
    {
        public Guid TenantId => tenantId;
        public Guid UserId => Guid.Empty;
    }
}
