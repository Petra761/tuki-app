using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Mvc;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;
using Tuki.ServiceDefaults;

namespace Tuki.Finance.Api;

[ApiController]
[Route("api/v1/categories")]
public sealed class CategoriesController(
    ListCategoriesUseCase listCategories,
    CreateCategoryUseCase createCategory,
    UpdateCategoryUseCase updateCategory,
    DeleteCategoryUseCase deleteCategory
) : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> List(
        [FromQuery]
        [AllowedValues(
            null,
            MovementTypeCodes.Expense,
            MovementTypeCodes.Income,
            ErrorMessage = "El tipo debe ser expense o income."
        )]
            string? type,
        CancellationToken cancellationToken
    )
    {
        MovementType? filter = type is null ? null : MovementTypeCodes.FromCode(type);
        var categories = await listCategories.ExecuteAsync(filter, cancellationToken);
        return Ok(new CategoryListResponse(categories.Select(CategoryResponse.From).ToList()));
    }

    [HttpPost]
    public async Task<IActionResult> Create(CreateCategoryRequest request, CancellationToken cancellationToken)
    {
        var category = await createCategory.ExecuteAsync(
            request.Name,
            MovementTypeCodes.FromCode(request.Type),
            request.Icon,
            cancellationToken
        );

        return category is null
            ? DuplicateName()
            : StatusCode(StatusCodes.Status201Created, CategoryResponse.From(category));
    }

    [HttpPut("{categoryId:guid}")]
    public async Task<IActionResult> Update(
        Guid categoryId,
        UpdateCategoryRequest request,
        CancellationToken cancellationToken
    )
    {
        var result = await updateCategory.ExecuteAsync(categoryId, request.Name, request.Icon, cancellationToken);

        return result.Status switch
        {
            UpdateStatus.NotFound => CategoryNotFound(),
            UpdateStatus.DuplicateName => DuplicateName(),
            _ => Ok(CategoryResponse.From(result.Value!)),
        };
    }

    [HttpDelete("{categoryId:guid}")]
    public async Task<IActionResult> Delete(Guid categoryId, CancellationToken cancellationToken)
    {
        var result = await deleteCategory.ExecuteAsync(categoryId, cancellationToken);

        return result.Status switch
        {
            DeleteCategoryStatus.NotFound => CategoryNotFound(),
            DeleteCategoryStatus.InUse => CategoryInUse(result.MovementCount),
            _ => NoContent(),
        };
    }

    private ObjectResult CategoryNotFound() =>
        this.ProblemWithCode(StatusCodes.Status404NotFound, ErrorCodes.NotFound, "No existe esa categoría.");

    /// <summary>Lleva movementCount para que la app diga cuántos movimientos tiene.</summary>
    private ObjectResult CategoryInUse(int movementCount)
    {
        var result = this.ProblemWithCode(
            StatusCodes.Status409Conflict,
            ErrorCodes.CategoryInUse,
            "La categoría tiene movimientos."
        );
        if (result.Value is ProblemDetails problem)
        {
            problem.Extensions["movementCount"] = movementCount;
        }

        return result;
    }

    private ObjectResult DuplicateName() =>
        this.ProblemWithCode(
            StatusCodes.Status409Conflict,
            ErrorCodes.DuplicateName,
            "Ya tienes una categoría de ese tipo con ese nombre."
        );
}
