using System.Net;
using System.Text.Json;

namespace Tuki.Tests.Support;

public static class ProblemAssert
{
    /// <summary>Comprueba que la respuesta es ProblemDetails con el estado y el code esperados.</summary>
    public static async Task<JsonElement> Is(HttpResponseMessage response, HttpStatusCode status, string code)
    {
        Assert.Equal(status, response.StatusCode);
        Assert.Equal("application/problem+json", response.Content.Headers.ContentType?.MediaType);

        using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
        Assert.Equal((int)status, body.RootElement.GetProperty("status").GetInt32());
        Assert.Equal(code, body.RootElement.GetProperty("code").GetString());
        return body.RootElement.Clone();
    }
}
