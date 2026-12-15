using Microsoft.AspNetCore.Mvc;

namespace Tuki.ServiceDefaults;

public static class ControllerProblemExtensions
{
    /// <summary>Respuesta ProblemDetails con un <c>code</c> concreto, como invalid_credentials.</summary>
    public static ObjectResult ProblemWithCode(this ControllerBase controller, int status, string code, string title)
    {
        var result = controller.Problem(statusCode: status, title: title);
        if (result.Value is ProblemDetails problem)
        {
            problem.Extensions["code"] = code;
        }

        return result;
    }
}
