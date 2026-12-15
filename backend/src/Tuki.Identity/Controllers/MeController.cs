using Microsoft.AspNetCore.Mvc;
using Tuki.Identity.Application;
using Tuki.ServiceDefaults;

namespace Tuki.Identity.Api;

[ApiController]
[Route("api/v1/me")]
public sealed class MeController(GetProfileUseCase getProfile) : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> Get(CancellationToken cancellationToken)
    {
        var profile = await getProfile.ExecuteAsync(cancellationToken);

        // El token es válido pero su usuario ya no existe: la sesión no sirve.
        return profile is null
            ? this.ProblemWithCode(
                StatusCodes.Status401Unauthorized,
                ErrorCodes.Unauthorized,
                "La sesión no es válida."
            )
            : Ok(UserResponse.From(profile));
    }
}
