using Tuki.ServiceDefaults;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddTukiProblemDetails();
builder.Services.AddControllers();

var app = builder.Build();

app.UseTukiProblemDetails();

// Interno: el Gateway no lo expone. Sirve para comprobar que el servicio arrancó.
app.MapGet("/health", () => Results.Ok(new { status = "ok", service = "identity" }));

app.MapControllers();

app.Run();
