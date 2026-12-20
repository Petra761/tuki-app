using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Tuki.Identity.Application;
using Tuki.ServiceDefaults;

namespace Tuki.Identity.Api;

[ApiController]
[Route("api/v1/auth")]
[AllowAnonymous]
public sealed class AuthController(
    LoginUseCase login,
    RegisterUseCase register,
    LoginWithGoogleUseCase loginWithGoogle,
    LoginWithGitHubUseCase loginWithGitHub
) : ControllerBase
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

    [HttpPost("register")]
    public async Task<IActionResult> Register(RegisterRequest request, CancellationToken cancellationToken)
    {
        var session = await register.ExecuteAsync(request.Name, request.Email, request.Password, cancellationToken);

        return session is null
            ? this.ProblemWithCode(
                StatusCodes.Status409Conflict,
                ErrorCodes.EmailTaken,
                "Ese correo ya está registrado."
            )
            : StatusCode(StatusCodes.Status201Created, SessionResponse.From(session));
    }

    [HttpPost("google")]
    public async Task<IActionResult> Google(GoogleLoginRequest request, CancellationToken cancellationToken)
    {
        var session = await loginWithGoogle.ExecuteAsync(request.IdToken, cancellationToken);

        return session is null
            ? this.ProblemWithCode(
                StatusCodes.Status401Unauthorized,
                ErrorCodes.InvalidGoogleToken,
                "Google no validó el inicio de sesión."
            )
            : Ok(SessionResponse.From(session));
    }

    [HttpPost("github")]
    public async Task<IActionResult> GitHub(GitHubLoginRequest request, CancellationToken cancellationToken)
    {
        var session = await loginWithGitHub.ExecuteAsync(request.Code, request.RedirectUri, cancellationToken);

        return session is null
            ? this.ProblemWithCode(
                StatusCodes.Status401Unauthorized,
                ErrorCodes.InvalidGitHubCode,
                "GitHub no validó el inicio de sesión."
            )
            : Ok(SessionResponse.From(session));
    }
}
