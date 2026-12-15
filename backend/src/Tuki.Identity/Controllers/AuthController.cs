using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Tuki.Identity.Application;
using Tuki.ServiceDefaults;

namespace Tuki.Identity.Api;

[ApiController]
[Route("api/v1/auth")]
[AllowAnonymous]
public sealed class AuthController(LoginUseCase login) : ControllerBase
{
    [HttpPost("login")]
    public async Task<IActionResult> Login(LoginRequest request, CancellationToken cancellationToken)
    {
        var session = await login.ExecuteAsync(request.Email, request.Password, cancellationToken);

        return session is null
            ? this.ProblemWithCode(
                StatusCodes.Status401Unauthorized,
                ErrorCodes.InvalidCredentials,
                "Correo o contraseña incorrectos."
            )
            : Ok(SessionResponse.From(session));
    }
}
