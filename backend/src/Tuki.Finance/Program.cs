using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc.ModelBinding.Metadata;
using Tuki.Finance.Application;
using Tuki.Finance.Infrastructure;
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

builder.Services.AddDbContext<FinanceContext>(options =>
    FinanceDatabase.Configure(options, builder.Configuration.GetConnectionString("Finance"))
);

// Application: casos de uso.
builder.Services.AddScoped<ListAccountsUseCase>();
builder.Services.AddScoped<CreateAccountUseCase>();
builder.Services.AddScoped<GetAccountUseCase>();
builder.Services.AddScoped<UpdateAccountUseCase>();
builder.Services.AddScoped<ArchiveAccountUseCase>();
builder.Services.AddScoped<ListCategoriesUseCase>();
builder.Services.AddScoped<CreateCategoryUseCase>();
builder.Services.AddScoped<UpdateCategoryUseCase>();
builder.Services.AddScoped<DeleteCategoryUseCase>();
builder.Services.AddScoped<GetTotalBalanceUseCase>();
builder.Services.AddScoped<GetMonthSummaryUseCase>();
builder.Services.AddScoped<ListMovementsUseCase>();
builder.Services.AddScoped<MovementRules>();
builder.Services.AddScoped<CreateMovementUseCase>();
builder.Services.AddScoped<GetMovementUseCase>();
builder.Services.AddScoped<UpdateMovementUseCase>();
builder.Services.AddScoped<DeleteMovementUseCase>();
builder.Services.AddScoped<GetSyncSnapshotUseCase>();
builder.Services.AddScoped<ApplySyncBatchUseCase>();

// Infrastructure: implementaciones de las interfaces de Application.
builder.Services.AddScoped<ITenantContext, HttpTenantContext>();
builder.Services.AddScoped<IAccountRepository, AccountRepository>();
builder.Services.AddScoped<ICategoryRepository, CategoryRepository>();
builder.Services.AddScoped<IMovementRepository, MovementRepository>();
builder.Services.AddScoped<ISyncSnapshotReader, SyncSnapshotReader>();
builder.Services.AddScoped<ITenantSeeder, TenantSeeder>();

var app = builder.Build();

await FinanceDatabase.PrepareAsync(app.Services);

app.UseTukiProblemDetails();
app.UseAuthentication();
app.UseAuthorization();

// Interno: el Gateway no lo expone. Sirve para comprobar que el servicio arrancó.
app.MapGet("/health", () => Results.Ok(new { status = "ok", service = "finance" })).AllowAnonymous();

app.MapControllers();

app.Run();
