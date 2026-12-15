namespace Tuki.Finance.Application;

/// <summary>
/// Eliminar una categoría (TK-75). Cuando existan los movimientos (TK-76), una que los tenga
/// no se elimina y responde category_in_use.
/// </summary>
public sealed class DeleteCategoryUseCase(ICategoryRepository categories)
{
    /// <returns>Falso si no existe o es de otro tenant.</returns>
    public Task<bool> ExecuteAsync(Guid id, CancellationToken cancellationToken) =>
        categories.DeleteAsync(id, cancellationToken);
}
