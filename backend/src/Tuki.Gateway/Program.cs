using Tuki.ServiceDefaults;

var builder = WebApplication.CreateBuilder(args);
builder.AddDotEnv();

// Sesión obligatoria (TK-33). En local se puede apagar con Gateway__RequireSession=false;
// fuera de desarrollo el Gateway no arranca si está apagada.
var requireSession = builder.Configuration.GetValue("Gateway:RequireSession", true);
if (!requireSession && !builder.Environment.IsDevelopment())
{
    throw new InvalidOperationException(
        "Gateway:RequireSession solo puede apagarse en desarrollo. Quita Gateway__RequireSession=false."
    );
}

builder.Services.AddTukiProblemDetails();
builder.AddTukiJwtAuthentication();
builder
    .Services.AddAuthorizationBuilder()
    .AddPolicy(GatewayPolicies.Session, policy =>
    {
        if (requireSession)
        {
            policy.RequireAuthenticatedUser();
        }
        else
        {
            policy.RequireAssertion(_ => true);
        }
    });
builder.Services.AddReverseProxy().LoadFromConfig(builder.Configuration.GetSection("ReverseProxy"));

var app = builder.Build();

app.UseTukiProblemDetails();
app.UseAuthentication();
app.UseAuthorization();

// Sin sesión: la app lo usa para saber que el backend responde.
app.MapGet("/api/v1/health", () => Results.Ok(new { status = "ok" }));

// Reparte el resto de /api/v1 a Identity y Finance según appsettings.json. Cada ruta dice
// en AuthorizationPolicy si pide sesión ("session") o no ("anonymous").
app.MapReverseProxy();

app.Run();

/// <summary>Nombre de la política que usan las rutas de appsettings.json.</summary>
internal static class GatewayPolicies
{
    public const string Session = "session";
}
