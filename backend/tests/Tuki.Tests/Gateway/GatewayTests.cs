using System.Net;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using Tuki.Tests.Support;

namespace Tuki.Tests.Gateway;

public sealed class GatewayTests(GatewayFixture fixture) : IClassFixture<GatewayFixture>
{
    private readonly HttpClient _client = fixture.Factory.CreateClient();

    private HttpRequestMessage Get(string path, string? token = null)
    {
        var request = new HttpRequestMessage(HttpMethod.Get, path);
        if (token is not null)
        {
            request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", token);
        }

        return request;
    }

    private string ValidToken() => TestTokens.Create(fixture.Factory.Jwt, Guid.NewGuid(), Guid.NewGuid());

    [Fact]
    public async Task Health_responds_ok_without_session()
    {
        var response = await _client.GetAsync("/api/v1/health");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Equal("application/json", response.Content.Headers.ContentType?.MediaType);
        Assert.Equal("""{"status":"ok"}""", await response.Content.ReadAsStringAsync());
    }

    [Theory]
    [InlineData("/api/v1/me", "identity")]
    [InlineData("/api/v1/accounts", "finance")]
    [InlineData("/api/v1/accounts/7b1e4a52-0000-0000-0000-000000000000/archive", "finance")]
    [InlineData("/api/v1/categories", "finance")]
    [InlineData("/api/v1/movements", "finance")]
    [InlineData("/api/v1/summary/month", "finance")]
    public async Task With_session_routes_each_prefix_to_its_service_keeping_the_path(string path, string service)
    {
        var response = await _client.SendAsync(Get(path, ValidToken()));
        var reply = await response.Content.ReadFromJsonAsync<StubReply>();

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Equal(service, reply!.Service);
        Assert.Equal(path, reply.Path);
    }

    [Theory]
    [InlineData("/api/v1/auth/login")]
    [InlineData("/api/v1/auth/google")]
    [InlineData("/api/v1/auth/github")]
    public async Task Auth_routes_do_not_need_a_session(string path)
    {
        var reply = await _client.GetFromJsonAsync<StubReply>(path);

        Assert.Equal("identity", reply!.Service);
        Assert.Equal(path, reply.Path);
    }

    [Theory]
    [InlineData("/api/v1/me")]
    [InlineData("/api/v1/accounts")]
    [InlineData("/api/v1/summary/balance")]
    public async Task Without_session_is_unauthorized_problem(string path)
    {
        var response = await _client.GetAsync(path);

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "unauthorized");
    }

    [Fact]
    public async Task Token_signed_with_another_key_is_unauthorized_problem()
    {
        var response = await _client.SendAsync(Get("/api/v1/accounts", TestTokens.WithWrongKey(fixture.Factory.Jwt)));

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "unauthorized");
    }

    [Fact]
    public async Task Expired_token_is_unauthorized_problem()
    {
        var expired = TestTokens.Create(fixture.Factory.Jwt, Guid.NewGuid(), Guid.NewGuid(), TimeSpan.FromHours(-1));

        var response = await _client.SendAsync(Get("/api/v1/accounts", expired));

        await ProblemAssert.Is(response, HttpStatusCode.Unauthorized, "unauthorized");
    }

    [Theory]
    [InlineData("/api/v1/unknown")]
    [InlineData("/api/v1/meals")]
    [InlineData("/accounts")]
    public async Task Unknown_route_is_not_found_problem(string path)
    {
        var response = await _client.SendAsync(Get(path, ValidToken()));

        await ProblemAssert.Is(response, HttpStatusCode.NotFound, "not_found");
    }

    [Fact]
    public async Task Service_down_is_service_unavailable_problem()
    {
        // Nadie escucha en el puerto 1: YARP no puede conectar con el servicio.
        await using var factory = new GatewayFactory("http://127.0.0.1:1/", "http://127.0.0.1:1/");
        var request = Get("/api/v1/accounts", TestTokens.Create(factory.Jwt, Guid.NewGuid(), Guid.NewGuid()));

        var response = await factory.CreateClient().SendAsync(request);

        await ProblemAssert.Is(response, HttpStatusCode.BadGateway, "service_unavailable");
    }

    [Fact]
    public async Task Session_can_be_turned_off_in_development()
    {
        await using var factory = new GatewayFactory(
            fixture.IdentityAddress,
            fixture.FinanceAddress,
            new Dictionary<string, string> { ["Gateway:RequireSession"] = "false" }
        );

        var reply = await factory.CreateClient().GetFromJsonAsync<StubReply>("/api/v1/accounts");

        Assert.Equal("finance", reply!.Service);
    }

    [Fact]
    public void Refuses_to_start_outside_development_without_session()
    {
        using var factory = new GatewayFactory(
            fixture.IdentityAddress,
            fixture.FinanceAddress,
            new Dictionary<string, string>
            {
                ["Gateway:RequireSession"] = "false",
                ["Jwt:SigningKey"] = "clave-de-produccion-de-prueba-0123456789abcdef",
            },
            environment: "Production"
        );

        var error = Assert.ThrowsAny<Exception>(() => factory.CreateClient());

        Assert.Contains("RequireSession", AllMessages(error));
    }

    [Fact]
    public void Refuses_to_start_outside_development_with_the_development_key()
    {
        using var factory = new GatewayFactory(
            fixture.IdentityAddress,
            fixture.FinanceAddress,
            new Dictionary<string, string> { ["Jwt:SigningKey"] = "solo-desarrollo-otra-clave-0123456789abcdef" },
            environment: "Production"
        );

        var error = Assert.ThrowsAny<Exception>(() => factory.CreateClient());

        Assert.Contains("clave de desarrollo", AllMessages(error));
    }

    private static string AllMessages(Exception error)
    {
        var messages = new List<string>();
        for (var current = error; current is not null; current = current.InnerException)
        {
            messages.Add(current.Message);
        }

        return string.Join(" | ", messages);
    }
}
