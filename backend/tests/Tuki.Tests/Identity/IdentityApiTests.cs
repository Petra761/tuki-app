extern alias identity;

using System.Net;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using Microsoft.IdentityModel.JsonWebTokens;
using Tuki.ServiceDefaults;
using Tuki.Tests.Support;
using DemoDataSeeder = identity::Tuki.Identity.Infrastructure.DemoDataSeeder;

namespace Tuki.Tests.Identity;

[Collection(PostgresCollection.Name)]
public sealed class IdentityApiTests(PostgresFixture postgres) : IAsyncLifetime
{
    private static readonly identity::Tuki.Identity.Infrastructure.DemoUser Ana = DemoDataSeeder.Ana;
    private static readonly identity::Tuki.Identity.Infrastructure.DemoUser Bruno = DemoDataSeeder.Bruno;

    private IdentityFactory _factory = null!;
    private HttpClient _client = null!;

    public Task InitializeAsync()
    {
        _factory = new IdentityFactory(postgres);
        _client = _factory.CreateClient();
        return Task.CompletedTask;
    }

    public async Task DisposeAsync() => await _factory.DisposeAsync();

    private Task<HttpResponseMessage> Login(string email, string password) =>
        _client.PostAsJsonAsync("/api/v1/auth/login", new { email, password });

    private Task<HttpResponseMessage> GetMe(string? token)
    {
        var request = new HttpRequestMessage(HttpMethod.Get, "/api/v1/me");
        if (token is not null)
        {
            request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", token);
        }

        return _client.SendAsync(request);
    }

    [Fact]
    public async Task Login_with_demo_user_returns_the_session_of_the_contract()
    {
        var response = await Login(Ana.Email, DemoDataSeeder.Password);

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
        var session = body.RootElement;
        Assert.Equal(7 * 24 * 60 * 60, session.GetProperty("expiresIn").GetInt32());
        var user = session.GetProperty("user");
        Assert.Equal(Ana.UserId, user.GetProperty("id").GetGuid());
        Assert.Equal(Ana.Email, user.GetProperty("email").GetString());
        Assert.Equal(Ana.Name, user.GetProperty("name").GetString());
        Assert.Equal("free", user.GetProperty("plan").GetString());

        var token = new JsonWebToken(session.GetProperty("accessToken").GetString());
        Assert.Equal(Ana.UserId.ToString(), token.GetClaim(TukiClaims.Subject).Value);
        Assert.Equal(Ana.TenantId.ToString(), token.GetClaim(TukiClaims.TenantId).Value);
        Assert.Equal(Ana.Email, token.GetClaim(TukiClaims.Email).Value);
        Assert.Equal(Ana.Name, token.GetClaim(TukiClaims.Name).Value);
    }

    [Fact]
    public async Task Login_ignores_uppercase_in_the_email()
    {
        var response = await Login("ANA@Tuki.TEST", DemoDataSeeder.Password);

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
    }

    [Theory]
    [InlineData("ana@tuki.test", "otra-clave")]
    [InlineData("nadie@tuki.test", "Demo1234")]
    public async Task Wrong_credentials_are_invalid_credentials_problem(string email, string password)
    {
        var response = await Login(email, password);

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "invalid_credentials");
    }

    [Fact]
    public async Task Missing_fields_are_validation_problem_with_errors_by_field()
    {
        var response = await _client.PostAsJsonAsync("/api/v1/auth/login", new { email = "no-es-un-correo" });

        var problem = await ProblemAssert.Is(response, HttpStatusCode.BadRequest, "validation_error");
        var errors = problem.GetProperty("errors");
        Assert.True(errors.TryGetProperty("email", out _));
        Assert.True(errors.TryGetProperty("password", out _));
    }

    [Fact]
    public async Task Me_returns_the_profile_of_the_session()
    {
        var login = await (await Login(Bruno.Email, DemoDataSeeder.Password)).Content.ReadFromJsonAsync<JsonElement>();

        var response = await GetMe(login.GetProperty("accessToken").GetString());

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var user = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal(Bruno.UserId, user.GetProperty("id").GetGuid());
        Assert.Equal(Bruno.Email, user.GetProperty("email").GetString());
        Assert.Equal(Bruno.Name, user.GetProperty("name").GetString());
        Assert.Equal("free", user.GetProperty("plan").GetString());
        Assert.False(user.TryGetProperty("passwordHash", out _));
    }

    [Fact]
    public async Task Me_without_token_is_unauthorized_problem()
    {
        var response = await GetMe(token: null);

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "unauthorized");
    }

    [Fact]
    public async Task Me_with_a_token_signed_with_another_key_is_unauthorized_problem()
    {
        var response = await GetMe(TestTokens.WithWrongKey(_factory.Jwt));

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "unauthorized");
    }

    [Fact]
    public async Task Me_does_not_find_a_user_of_another_tenant()
    {
        // Token válido con el usuario de Ana pero el tenant de Bruno: el filtro no la deja ver.
        var token = TestTokens.Create(_factory.Jwt, Ana.UserId, Bruno.TenantId);

        var response = await GetMe(token);

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "unauthorized");
    }
}
