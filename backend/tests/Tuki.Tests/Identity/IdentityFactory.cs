extern alias identity;

using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Options;
using Tuki.ServiceDefaults;
using Tuki.Tests.Support;
using IdentityProgram = identity::Program;

namespace Tuki.Tests.Identity;

/// <summary>Identity en memoria, con su base en el PostgreSQL de Testcontainers y los datos demo.</summary>
public sealed class IdentityFactory(PostgresFixture postgres) : WebApplicationFactory<IdentityProgram>
{
    public JwtOptions Jwt => Services.GetRequiredService<IOptions<JwtOptions>>().Value;

    protected override void ConfigureWebHost(IWebHostBuilder builder)
    {
        builder.UseEnvironment("Development");
        builder.UseSetting("DotEnv:Enabled", "false");
        builder.UseSetting("Jwt:SigningKey", TestTokens.SigningKey);
        builder.UseSetting("ConnectionStrings:Identity", postgres.ConnectionString);
        builder.UseSetting("DemoData:Enabled", "true");
    }
}
