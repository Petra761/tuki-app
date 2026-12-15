using System.Net;
using System.Net.Http.Json;
using System.Text.Json;

namespace Tuki.Tests.Gateway;

public sealed class GatewayTests(GatewayFixture fixture) : IClassFixture<GatewayFixture>
{
    private readonly HttpClient _client = fixture.Factory.CreateClient();

    [Fact]
    public async Task Health_responds_ok()
    {
        var response = await _client.GetAsync("/api/v1/health");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Equal("application/json", response.Content.Headers.ContentType?.MediaType);
        Assert.Equal("""{"status":"ok"}""", await response.Content.ReadAsStringAsync());
    }

    [Theory]
    [InlineData("/api/v1/auth/login", "identity")]
    [InlineData("/api/v1/auth/google", "identity")]
    [InlineData("/api/v1/me", "identity")]
    [InlineData("/api/v1/accounts", "finance")]
    [InlineData("/api/v1/accounts/7b1e4a52-0000-0000-0000-000000000000/archive", "finance")]
    [InlineData("/api/v1/categories", "finance")]
    [InlineData("/api/v1/movements", "finance")]
    [InlineData("/api/v1/summary/month", "finance")]
    public async Task Routes_each_prefix_to_its_service_keeping_the_path(string path, string service)
    {
        var reply = await _client.GetFromJsonAsync<StubReply>(path);

        Assert.NotNull(reply);
        Assert.Equal(service, reply.Service);
        Assert.Equal(path, reply.Path);
    }

    [Theory]
    [InlineData("/api/v1/unknown")]
    [InlineData("/api/v1/meals")]
    [InlineData("/accounts")]
    public async Task Unknown_route_is_not_found_problem(string path)
    {
        var response = await _client.GetAsync(path);

        await AssertProblem(response, HttpStatusCode.NotFound, "not_found");
    }

    [Fact]
    public async Task Service_down_is_service_unavailable_problem()
    {
        // Nadie escucha en el puerto 1: YARP no puede conectar con el servicio.
        await using var factory = new GatewayFactory("http://127.0.0.1:1/", "http://127.0.0.1:1/");
        var client = factory.CreateClient();

        var response = await client.GetAsync("/api/v1/accounts");

        await AssertProblem(response, HttpStatusCode.BadGateway, "service_unavailable");
    }

    private static async Task AssertProblem(HttpResponseMessage response, HttpStatusCode status, string code)
    {
        Assert.Equal(status, response.StatusCode);
        Assert.Equal("application/problem+json", response.Content.Headers.ContentType?.MediaType);

        using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
        Assert.Equal((int)status, body.RootElement.GetProperty("status").GetInt32());
        Assert.Equal(code, body.RootElement.GetProperty("code").GetString());
    }
}
