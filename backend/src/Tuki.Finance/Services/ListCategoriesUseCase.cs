using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Ver mis categorías, todas o solo las de un tipo (TK-72).</summary>
public sealed class ListCategoriesUseCase(ITenantSeeder seeder, ICategoryRepository categories)
{
    public async Task<IReadOnlyList<CategoryDetails>> ExecuteAsync(
        MovementType? type, CancellationToken cancellationToken)
    {
        await seeder.EnsureSeededAsync(cancellationToken);
        var found = await categories.ListAsync(type, cancellationToken);

        return found
            .OrderBy(category => category.Name, StringComparer.InvariantCultureIgnoreCase)
            .ThenBy(category => category.Type)
            .Select(CategoryDetails.From)
            .ToList();
    }
}
