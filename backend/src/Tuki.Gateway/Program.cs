using Tuki.ServiceDefaults;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddTukiProblemDetails();
builder.Services.AddReverseProxy()
    .LoadFromConfig(builder.Configuration.GetSection("ReverseProxy"));

var app = builder.Build();

app.UseTukiProblemDetails();

// Sin sesión: la app lo usa para saber que el backend responde.
app.MapGet("/api/v1/health", () => Results.Ok(new { status = "ok" }));

// Reparte el resto de /api/v1 a Identity y Finance según appsettings.json.
app.MapReverseProxy();

app.Run();
