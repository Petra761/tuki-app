using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;

namespace Tuki.Tests.Gateway;

/// <summary>Levanta el Gateway en memoria apuntando a las direcciones que se le pasen.</summary>
public sealed class GatewayFactory(string identityAddress, string financeAddress)
    : WebApplicationFactory<Program>
{
    protected override void ConfigureWebHost(IWebHostBuilder builder)
    {
        builder.UseSetting("ReverseProxy:Clusters:identity:Destinations:default:Address", identityAddress);
        builder.UseSetting("ReverseProxy:Clusters:finance:Destinations:default:Address", financeAddress);
    }
}
