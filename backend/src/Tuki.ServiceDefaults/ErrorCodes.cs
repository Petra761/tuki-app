using Microsoft.AspNetCore.Http;

namespace Tuki.ServiceDefaults;

/// <summary>
/// Códigos estables del campo <c>code</c> de ProblemDetails. La app los traduce a sus
/// propios mensajes, así que no se renombran. Ver docs/api/contrato-de-api.md.
/// </summary>
public static class ErrorCodes
{
    public const string ValidationError = "validation_error";
    public const string Unauthorized = "unauthorized";
    public const string NotFound = "not_found";
    public const string InvalidCredentials = "invalid_credentials";
    public const string InvalidGoogleToken = "invalid_google_token";
    public const string InvalidGitHubCode = "invalid_github_code";
    public const string EmailTaken = "email_taken";
    public const string DuplicateName = "duplicate_name";
    public const string CategoryInUse = "category_in_use";

    // Respaldo para errores que el contrato todavía no nombra.
    public const string RequestError = "request_error";
    public const string InternalError = "internal_error";
    public const string ServiceUnavailable = "service_unavailable";

    /// <summary>Código por defecto para un estado HTTP, cuando nadie fijó uno más preciso.</summary>
    public static string FromStatus(int status) =>
        status switch
        {
            StatusCodes.Status400BadRequest => ValidationError,
            StatusCodes.Status401Unauthorized => Unauthorized,
            StatusCodes.Status404NotFound => NotFound,
            StatusCodes.Status502BadGateway
            or StatusCodes.Status503ServiceUnavailable
            or StatusCodes.Status504GatewayTimeout => ServiceUnavailable,
            >= 500 => InternalError,
            _ => RequestError,
        };
}
