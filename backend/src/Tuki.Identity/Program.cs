using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc.ModelBinding.Metadata;
using Tuki.Identity.Application;
using Tuki.Identity.Infrastructure;
using Tuki.ServiceDefaults;

var builder = WebApplication.CreateBuilder(args);
builder.AddDotEnv();

builder.Services.AddTukiProblemDetails();
builder.AddTukiJwtAuthentication();

// Todo pide sesión, salvo lo marcado con [AllowAnonymous] o AllowAnonymous().
builder
    .Services.AddAuthorizationBuilder()
    .SetFallbackPolicy(new AuthorizationPolicyBuilder().RequireAuthenticatedUser().Build());

// Los errores de validación nombran los campos como el JSON: "email", no "Email".
builder.Services.AddControllers(options =>
    options.ModelMetadataDetailsProviders.Add(new SystemTextJsonValidationMetadataProvider())
);
builder.Services.AddHttpContextAccessor();
builder.Services.AddSingleton(TimeProvider.System);

builder.Services.AddDbContext<IdentityContext>(options =>
    IdentityDatabase.Configure(options, builder.Configuration.GetConnectionString("Identity"))
);

// Application: casos de uso.
builder.Services.AddScoped<LoginUseCase>();
builder.Services.AddScoped<RegisterUseCase>();
builder.Services.AddScoped<LoginWithGoogleUseCase>();
builder.Services.AddScoped<LoginWithGitHubUseCase>();
builder.Services.AddScoped<GetProfileUseCase>();

// Infrastructure: implementaciones de las interfaces de Application.
builder.Services.AddScoped<ITenantContext, HttpTenantContext>();
builder.Services.AddScoped<IUserRepository, UserRepository>();
builder.Services.AddSingleton<IPasswordHasher, PasswordHasher>();
builder.Services.AddSingleton<ITokenIssuer, JwtTokenIssuer>();
builder.Services.AddSingleton<IGoogleTokenValidator, GoogleTokenValidator>();
builder.Services.AddHttpClient<IGitHubCodeExchanger, GitHubCodeExchanger>(http =>
    http.Timeout = TimeSpan.FromSeconds(10)
);
builder.Services.AddScoped<DemoDataSeeder>();

var app = builder.Build();

await IdentityDatabase.PrepareAsync(app.Services, app.Configuration.GetValue("DemoData:Enabled", false));

app.UseTukiProblemDetails();
app.UseAuthentication();
app.UseAuthorization();

// Interno: el Gateway no lo expone. Sirve para comprobar que el servicio arrancó.
app.MapGet("/health", () => Results.Ok(new { status = "ok", service = "identity" })).AllowAnonymous();

app.MapControllers();

app.Run();
