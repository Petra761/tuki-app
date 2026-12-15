using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Options;
using Tuki.ServiceDefaults;
using Tuki.Tests.Support;

namespace Tuki.Tests.Gateway;

/// <summary>Levanta el Gateway en memoria apuntando a las direcciones que se le pasen.</summary>
public sealed class GatewayFactory(
    string identityAddress,
    string financeAddress,
    IReadOnlyDictionary<string, string>? settings = null,
    string environment = "Development")
    : WebApplicationFactory<Program>
{
    public JwtOptions Jwt => Services.GetRequiredService<IOptions<JwtOptions>>().Value;

    protected override void ConfigureWebHost(IWebHostBuilder builder)
    {
        builder.UseEnvironment(environment);
        builder.UseSetting("DotEnv:Enabled", "false");
        builder.UseSetting("Jwt:SigningKey", TestTokens.SigningKey);
        builder.UseSetting("ReverseProxy:Clusters:identity:Destinations:default:Address", identityAddress);
        builder.UseSetting("ReverseProxy:Clusters:finance:Destinations:default:Address", financeAddress);
        foreach (var (key, value) in settings ?? new Dictionary<string, string>())
        {
            builder.UseSetting(key, value);
        }
    }
}
