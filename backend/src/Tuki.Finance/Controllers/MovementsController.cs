using Microsoft.AspNetCore.Mvc;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

[ApiController]
[Route("api/v1/movements")]
public sealed class MovementsController(ListMovementsUseCase listMovements, CreateMovementUseCase createMovement)
    : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> List(
        [FromQuery] ListMovementsRequest request, CancellationToken cancellationToken)
    {
        var movements = await listMovements.ExecuteAsync(request.ToFilter(), cancellationToken);
        return Ok(new MovementListResponse(movements.Select(MovementResponse.From).ToList()));
    }

    [HttpPost]
    public async Task<IActionResult> Create(CreateMovementRequest request, CancellationToken cancellationToken)
    {
        var result = await createMovement.ExecuteAsync(
            MovementTypeCodes.FromCode(request.Type), request.ToData(), cancellationToken);

        return result.Movement is null
            ? InvalidMovement(result.Errors)
            : StatusCode(StatusCodes.Status201Created, MovementResponse.From(result.Movement));
    }

    private ActionResult InvalidMovement(IEnumerable<MovementError> errors)
    {
        foreach (var error in errors)
        {
            var (field, message) = error switch
            {
                MovementError.FutureDate => ("date", "La fecha no puede ser futura."),
                MovementError.AccountNotAvailable => ("accountId", "Elige una de tus cuentas activas."),
                MovementError.CategoryNotAvailable => ("categoryId", "Elige una de tus categorías de ese tipo."),
                _ => throw new ArgumentOutOfRangeException(nameof(errors), error, "Error de movimiento sin mensaje."),
            };
            ModelState.AddModelError(field, message);
        }

        return ValidationProblem();
    }
}
