extern alias identity;

using System.Net;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.DependencyInjection.Extensions;
using Tuki.Tests.Support;
using DemoDataSeeder = identity::Tuki.Identity.Infrastructure.DemoDataSeeder;
using IGitHubCodeExchanger = identity::Tuki.Identity.Application.IGitHubCodeExchanger;
using IGoogleTokenValidator = identity::Tuki.Identity.Application.IGoogleTokenValidator;
using ProviderIdentity = identity::Tuki.Identity.Application.ProviderIdentity;

namespace Tuki.Tests.Identity;

/// <summary>Registro (TK-62) e inicio de sesión con Google, con Google simulado.</summary>
[Collection(PostgresCollection.Name)]
public sealed class RegisterAndGoogleApiTests(PostgresFixture postgres) : IAsyncLifetime
{
    private IdentityFactory _factory = null!;
    private WebApplicationFactory<identity::Program> _withGoogle = null!;
    private HttpClient _client = null!;
    private HttpClient _googleClient = null!;

    public Task InitializeAsync()
    {
        _factory = new IdentityFactory(postgres);
        _client = _factory.CreateClient();
        _withGoogle = _factory.WithWebHostBuilder(builder =>
            builder.ConfigureServices(services =>
            {
                services.RemoveAll<IGoogleTokenValidator>();
                services.AddSingleton<IGoogleTokenValidator, FakeGoogleValidator>();
                services.RemoveAll<IGitHubCodeExchanger>();
                services.AddSingleton<IGitHubCodeExchanger, FakeGitHubExchanger>();
            })
        );
        _googleClient = _withGoogle.CreateClient();
        return Task.CompletedTask;
    }

    public async Task DisposeAsync()
    {
        await _withGoogle.DisposeAsync();
        await _factory.DisposeAsync();
    }

    private static string NewEmail() => $"nuevo-{Guid.NewGuid():N}@tuki.test";

    private Task<HttpResponseMessage> Register(string name, string email, string password) =>
        _client.PostAsJsonAsync(
            "/api/v1/auth/register",
            new
            {
                name,
                email,
                password,
            }
        );

    private async Task<HttpResponseMessage> GetMe(string accessToken)
    {
        var request = new HttpRequestMessage(HttpMethod.Get, "/api/v1/me");
        request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", accessToken);
        return await _client.SendAsync(request);
    }

    [Fact]
    public async Task Register_returns_201_with_a_session_that_opens_the_profile()
    {
        var email = NewEmail();

        var response = await Register("Carla Soto", email, "clave1234");

        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        var session = await response.Content.ReadFromJsonAsync<JsonElement>();
        var user = session.GetProperty("user");
        Assert.Equal(email, user.GetProperty("email").GetString());
        Assert.Equal("Carla Soto", user.GetProperty("name").GetString());
        Assert.Equal("free", user.GetProperty("plan").GetString());

        var me = await GetMe(session.GetProperty("accessToken").GetString()!);
        Assert.Equal(HttpStatusCode.OK, me.StatusCode);
    }

    [Fact]
    public async Task A_registered_user_can_log_in_with_the_same_password()
    {
        var email = NewEmail();
        await Register("Carla", email, "clave1234");

        var login = await _client.PostAsJsonAsync("/api/v1/auth/login", new { email, password = "clave1234" });

        Assert.Equal(HttpStatusCode.OK, login.StatusCode);
    }

    [Fact]
    public async Task Each_registration_gets_its_own_tenant()
    {
        var first = await (await Register("Uno", NewEmail(), "clave1234")).Content.ReadFromJsonAsync<JsonElement>();
        var second = await (await Register("Dos", NewEmail(), "clave1234")).Content.ReadFromJsonAsync<JsonElement>();

        var tenantOf = (JsonElement session) =>
            new Microsoft.IdentityModel.JsonWebTokens.JsonWebToken(session.GetProperty("accessToken").GetString())
                .GetClaim("tenant_id")
                .Value;

        Assert.NotEqual(tenantOf(first), tenantOf(second));
    }

    [Theory]
    [InlineData("ana@tuki.test")]
    [InlineData("  ANA@Tuki.Test ")]
    public async Task Register_with_a_taken_email_is_email_taken_problem(string email)
    {
        var response = await Register("Otra Ana", email, "clave1234");

        await ProblemAssert.Is(response, HttpStatusCode.Conflict, "email_taken");
    }

    [Fact]
    public async Task Register_with_invalid_data_is_validation_problem_with_errors_by_field()
    {
        var response = await _client.PostAsJsonAsync(
            "/api/v1/auth/register",
            new
            {
                name = "",
                email = "no-es-un-correo",
                password = "corta",
            }
        );

        var problem = await ProblemAssert.Is(response, HttpStatusCode.BadRequest, "validation_error");
        var errors = problem.GetProperty("errors");
        Assert.True(errors.TryGetProperty("name", out _));
        Assert.True(errors.TryGetProperty("email", out _));
        Assert.True(errors.TryGetProperty("password", out _));
    }

    [Fact]
    public async Task Google_with_a_valid_token_creates_the_user_and_returns_the_session()
    {
        var response = await _googleClient.PostAsJsonAsync(
            "/api/v1/auth/google",
            new { idToken = FakeGoogleValidator.NewUser }
        );

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var session = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal(FakeGoogleValidator.NewUserEmail, session.GetProperty("user").GetProperty("email").GetString());

        // Entrar de nuevo es la misma cuenta, no una nueva.
        var again = await (
            await _googleClient.PostAsJsonAsync("/api/v1/auth/google", new { idToken = FakeGoogleValidator.NewUser })
        ).Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal(
            session.GetProperty("user").GetProperty("id").GetGuid(),
            again.GetProperty("user").GetProperty("id").GetGuid()
        );
    }

    [Fact]
    public async Task Google_with_the_email_of_an_existing_user_enters_that_account()
    {
        var response = await _googleClient.PostAsJsonAsync(
            "/api/v1/auth/google",
            new { idToken = FakeGoogleValidator.Ana }
        );

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var session = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal(DemoDataSeeder.Ana.UserId, session.GetProperty("user").GetProperty("id").GetGuid());
    }

    [Theory]
    [InlineData("token-falso")]
    [InlineData(FakeGoogleValidator.Unverified)]
    public async Task Google_with_an_invalid_token_is_invalid_google_token_problem(string idToken)
    {
        var response = await _googleClient.PostAsJsonAsync("/api/v1/auth/google", new { idToken });

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "invalid_google_token");
    }

    [Fact]
    public async Task Google_without_a_token_is_validation_problem()
    {
        var response = await _googleClient.PostAsJsonAsync("/api/v1/auth/google", new { });

        await ProblemAssert.Is(response, HttpStatusCode.BadRequest, "validation_error");
    }

    [Fact]
    public async Task Google_without_a_configured_client_id_rejects_every_token()
    {
        // Sin Google:ClientId el validador real no puede comprobar nada y no deja entrar a nadie.
        var response = await _client.PostAsJsonAsync("/api/v1/auth/google", new { idToken = "cualquiera" });

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "invalid_google_token");
    }

    [Fact]
    public async Task GitHub_with_a_valid_code_creates_the_user_and_returns_the_session()
    {
        var response = await _googleClient.PostAsJsonAsync("/api/v1/auth/github", new { code = "codigo-valido" });

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var session = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal("github.nuevo@tuki.test", session.GetProperty("user").GetProperty("email").GetString());
    }

    [Fact]
    public async Task GitHub_with_an_invalid_code_is_invalid_github_code_problem()
    {
        var response = await _googleClient.PostAsJsonAsync("/api/v1/auth/github", new { code = "codigo-falso" });

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "invalid_github_code");
    }

    [Fact]
    public async Task GitHub_without_a_code_is_validation_problem()
    {
        var response = await _googleClient.PostAsJsonAsync("/api/v1/auth/github", new { });

        await ProblemAssert.Is(response, HttpStatusCode.BadRequest, "validation_error");
    }

    [Fact]
    public async Task GitHub_without_configured_credentials_rejects_every_code()
    {
        var response = await _client.PostAsJsonAsync("/api/v1/auth/github", new { code = "cualquiera" });

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "invalid_github_code");
    }

    private sealed class FakeGitHubExchanger : IGitHubCodeExchanger
    {
        public Task<ProviderIdentity?> ExchangeAsync(
            string code,
            string? redirectUri,
            CancellationToken cancellationToken
        ) =>
            Task.FromResult<ProviderIdentity?>(
                code == "codigo-valido" ? new ProviderIdentity("github.nuevo@tuki.test", true, "Gabi Hub") : null
            );
    }

    private sealed class FakeGoogleValidator : IGoogleTokenValidator
    {
        public const string NewUser = "token-usuario-nuevo";
        public const string NewUserEmail = "google.nueva@tuki.test";
        public const string Ana = "token-ana";
        public const string Unverified = "token-sin-verificar";

        public Task<ProviderIdentity?> ValidateAsync(string idToken, CancellationToken cancellationToken) =>
            Task.FromResult<ProviderIdentity?>(
                idToken switch
                {
                    NewUser => new ProviderIdentity(NewUserEmail, true, "Gloria Google"),
                    Ana => new ProviderIdentity("ana@tuki.test", true, "Ana Rojas"),
                    Unverified => new ProviderIdentity("ana@tuki.test", false, "Ana Rojas"),
                    _ => null,
                }
            );
    }
}
