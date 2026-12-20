using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Crear una categoría en el tenant de la sesión (TK-73).</summary>
public sealed class CreateCategoryUseCase(
    ITenantContext session,
    ITenantSeeder seeder,
    ICategoryRepository categories,
    TimeProvider time
)
{
    /// <returns>La categoría creada, o nulo si ya hay otra del mismo tipo con ese nombre.</returns>
    public async Task<CategoryDetails?> ExecuteAsync(
        string name,
        MovementType type,
        string icon,
        CancellationToken cancellationToken
    )
    {
        // Antes que nada las semilla: si no, esta categoría podría quitarle el nombre a una de ellas.
        await seeder.EnsureSeededAsync(cancellationToken);

        var now = time.GetUtcNow();
        var category = new Category
        {
            Id = Guid.CreateVersion7(now),
            TenantId = session.TenantId,
            Name = name,
            Type = type,
            Icon = icon,
            CreatedAt = now,
        };

        return await categories.TryAddAsync(category, cancellationToken)
            ? CategoryDetails.From(category, monthMovementCount: 0)
            : null;
    }
}
