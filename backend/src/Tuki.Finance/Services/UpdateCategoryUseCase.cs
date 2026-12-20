using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Cambiar el nombre y el ícono de una categoría (TK-74). El tipo no se toca.</summary>
public sealed class UpdateCategoryUseCase(
    ICategoryRepository categories,
    IMovementRepository movements,
    TimeProvider time
)
{
    public async Task<UpdateResult<CategoryDetails>> ExecuteAsync(
        Guid id,
        string name,
        string icon,
        CancellationToken cancellationToken
    )
    {
        var category = await categories.FindAsync(id, cancellationToken);
        if (category is null)
        {
            return new UpdateResult<CategoryDetails>(UpdateStatus.NotFound);
        }

        category.Name = name;
        category.Icon = icon;

        if (!await categories.TryUpdateAsync(category, cancellationToken))
        {
            return new UpdateResult<CategoryDetails>(UpdateStatus.DuplicateName);
        }

        var counts = await movements.CountByCategorySinceAsync(
            BoliviaCalendar.FirstDayOfMonth(time.GetUtcNow()),
            cancellationToken
        );
        return new UpdateResult<CategoryDetails>(
            UpdateStatus.Updated,
            CategoryDetails.From(category, counts.GetValueOrDefault(id))
        );
    }
}
