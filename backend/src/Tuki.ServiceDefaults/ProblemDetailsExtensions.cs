using Microsoft.AspNetCore.Builder;
using Microsoft.Extensions.DependencyInjection;

namespace Tuki.ServiceDefaults;

public static class ProblemDetailsExtensions
{
    /// <summary>
    /// Hace que todo error salga como ProblemDetails (RFC 9457) con el campo <c>code</c>.
    /// Si quien arma el error ya puso un <c>code</c>, se respeta.
    /// </summary>
    public static IServiceCollection AddTukiProblemDetails(this IServiceCollection services) =>
        services.AddProblemDetails(options =>
            options.CustomizeProblemDetails = context =>
            {
                var status = context.ProblemDetails.Status ?? context.HttpContext.Response.StatusCode;
                context.ProblemDetails.Extensions.TryAdd("code", ErrorCodes.FromStatus(status));
            }
        );

    /// <summary>
    /// Convierte en ProblemDetails las excepciones sin manejar y las respuestas de error sin
    /// cuerpo, como un 404 de una ruta que no existe o un 502 de un servicio caído.
    /// </summary>
    public static WebApplication UseTukiProblemDetails(this WebApplication app)
    {
        app.UseExceptionHandler();
        app.UseStatusCodePages();
        return app;
    }
}
