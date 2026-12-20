using System.Net.Http.Headers;
using System.Text.Json;
using Tuki.Identity.Application;

namespace Tuki.Identity.Infrastructure;

/// <summary>
/// Cambia el código de autorización de GitHub por un token de acceso (con el secreto de la app,
/// que nunca sale del backend) y lee el nombre y el correo principal verificado de la persona.
/// Necesita <c>GitHub:ClientId</c> y <c>GitHub:ClientSecret</c>.
/// </summary>
public sealed class GitHubCodeExchanger(
    HttpClient http,
    IConfiguration configuration,
    ILogger<GitHubCodeExchanger> logger
) : IGitHubCodeExchanger
{
    public async Task<ProviderIdentity?> ExchangeAsync(
        string code,
        string? redirectUri,
        CancellationToken cancellationToken
    )
    {
        var clientId = configuration["GitHub:ClientId"];
        var clientSecret = configuration["GitHub:ClientSecret"];
        if (string.IsNullOrWhiteSpace(clientId) || string.IsNullOrWhiteSpace(clientSecret))
        {
            logger.LogWarning("GitHub:ClientId o GitHub:ClientSecret no están configurados.");
            return null;
        }

        try
        {
            var accessToken = await GetAccessTokenAsync(clientId, clientSecret, code, redirectUri, cancellationToken);
            if (accessToken is null)
            {
                return null;
            }

            var email = await GetPrimaryVerifiedEmailAsync(accessToken, cancellationToken);
            if (email is null)
            {
                return null;
            }

            return new ProviderIdentity(email, true, await GetNameAsync(accessToken, cancellationToken));
        }
        catch (Exception ex) when (ex is HttpRequestException or JsonException or TaskCanceledException)
        {
            logger.LogWarning(ex, "No se pudo consultar a GitHub.");
            return null;
        }
    }

    private async Task<string?> GetAccessTokenAsync(
        string clientId,
        string clientSecret,
        string code,
        string? redirectUri,
        CancellationToken cancellationToken
    )
    {
        var form = new Dictionary<string, string>
        {
            ["client_id"] = clientId,
            ["client_secret"] = clientSecret,
            ["code"] = code,
        };
        if (!string.IsNullOrWhiteSpace(redirectUri))
        {
            form["redirect_uri"] = redirectUri;
        }

        using var request = new HttpRequestMessage(HttpMethod.Post, "https://github.com/login/oauth/access_token")
        {
            Content = new FormUrlEncodedContent(form),
        };
        request.Headers.Accept.Add(new MediaTypeWithQualityHeaderValue("application/json"));

        using var response = await http.SendAsync(request, cancellationToken);
        if (!response.IsSuccessStatusCode)
        {
            return null;
        }

        // GitHub responde 200 también cuando el código es inválido, con "error" en el cuerpo.
        using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync(cancellationToken));
        return body.RootElement.TryGetProperty("access_token", out var token) ? token.GetString() : null;
    }

    private async Task<string?> GetPrimaryVerifiedEmailAsync(string accessToken, CancellationToken cancellationToken)
    {
        using var response = await SendApiAsync("user/emails", accessToken, cancellationToken);
        if (!response.IsSuccessStatusCode)
        {
            return null;
        }

        using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync(cancellationToken));
        foreach (var item in body.RootElement.EnumerateArray())
        {
            if (item.GetProperty("primary").GetBoolean() && item.GetProperty("verified").GetBoolean())
            {
                return item.GetProperty("email").GetString();
            }
        }

        return null;
    }

    private async Task<string?> GetNameAsync(string accessToken, CancellationToken cancellationToken)
    {
        using var response = await SendApiAsync("user", accessToken, cancellationToken);
        if (!response.IsSuccessStatusCode)
        {
            return null;
        }

        using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync(cancellationToken));
        var name = body.RootElement.TryGetProperty("name", out var n) ? n.GetString() : null;
        return string.IsNullOrWhiteSpace(name)
            ? body.RootElement.TryGetProperty("login", out var login)
                ? login.GetString()
                : null
            : name;
    }

    private Task<HttpResponseMessage> SendApiAsync(string path, string accessToken, CancellationToken cancellationToken)
    {
        var request = new HttpRequestMessage(HttpMethod.Get, $"https://api.github.com/{path}");
        request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", accessToken);
        request.Headers.Accept.Add(new MediaTypeWithQualityHeaderValue("application/vnd.github+json"));
        request.Headers.UserAgent.Add(new ProductInfoHeaderValue("tuki-identity", "1.0"));
        return http.SendAsync(request, cancellationToken);
    }
}
