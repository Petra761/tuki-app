using Microsoft.AspNetCore.Builder;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Http;

namespace Tuki.Tests.Gateway;

/// <summary>
/// Servicio falso que hace de Identity o Finance: responde su nombre y la ruta que recibió.
/// Escucha en un puerto libre de verdad, porque YARP reenvía por la red.
/// </summary>
public sealed class StubService : IAsyncDisposable
{
    private readonly WebApplication _app;

    private StubService(WebApplication app, string address)
    {
        _app = app;
        Address = address;
    }

    public string Address { get; }

    public static async Task<StubService> StartAsync(string name)
    {
        var builder = WebApplication.CreateSlimBuilder();
        builder.WebHost.UseUrls("http://127.0.0.1:0");
        var app = builder.Build();
        app.Run(context => context.Response.WriteAsJsonAsync(
            new StubReply(name, context.Request.Path.Value ?? "")));
        await app.StartAsync();
        return new StubService(app, app.Urls.Single());
    }

    public async ValueTask DisposeAsync() => await _app.DisposeAsync();
}

public sealed record StubReply(string Service, string Path);
