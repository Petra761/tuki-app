using Microsoft.AspNetCore.Mvc;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;
using Tuki.ServiceDefaults;

namespace Tuki.Finance.Api;

[ApiController]
[Route("api/v1/movements")]
public sealed class MovementsController(
    ListMovementsUseCase listMovements,
    CreateMovementUseCase createMovement,
    GetMovementUseCase getMovement,
    UpdateMovementUseCase updateMovement,
    DeleteMovementUseCase deleteMovement
) : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> List([FromQuery] ListMovementsRequest request, CancellationToken cancellationToken)
    {
        var movements = await listMovements.ExecuteAsync(request.ToFilter(), cancellationToken);
        return Ok(new MovementListResponse(movements.Select(MovementResponse.From).ToList()));
    }

    [HttpPost]
    public async Task<IActionResult> Create(CreateMovementRequest request, CancellationToken cancellationToken)
    {
        var result = await createMovement.ExecuteAsync(
            MovementTypeCodes.FromCode(request.Type),
            request.ToData(),
            cancellationToken
        );

        return result.Movement is null
            ? InvalidMovement(result.Errors)
            : StatusCode(StatusCodes.Status201Created, MovementResponse.From(result.Movement));
    }

    [HttpGet("{movementId:guid}")]
    public async Task<IActionResult> Get(Guid movementId, CancellationToken cancellationToken)
    {
        var movement = await getMovement.ExecuteAsync(movementId, cancellationToken);
        return movement is null ? MovementNotFound() : Ok(MovementResponse.From(movement));
    }

    [HttpPut("{movementId:guid}")]
    public async Task<IActionResult> Update(
        Guid movementId,
        UpdateMovementRequest request,
        CancellationToken cancellationToken
    )
    {
        var result = await updateMovement.ExecuteAsync(movementId, request.ToData(), cancellationToken);
        if (result is null)
        {
            return MovementNotFound();
        }

        return result.Movement is null ? InvalidMovement(result.Errors) : Ok(MovementResponse.From(result.Movement));
    }

    [HttpDelete("{movementId:guid}")]
    public async Task<IActionResult> Delete(Guid movementId, CancellationToken cancellationToken) =>
        await deleteMovement.ExecuteAsync(movementId, cancellationToken) ? NoContent() : MovementNotFound();

    private ObjectResult MovementNotFound() =>
        this.ProblemWithCode(StatusCodes.Status404NotFound, ErrorCodes.NotFound, "No existe ese movimiento.");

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
