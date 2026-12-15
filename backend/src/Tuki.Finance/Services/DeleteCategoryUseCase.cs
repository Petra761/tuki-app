namespace Tuki.Finance.Application;

/// <summary>Eliminar una categoría que no tiene movimientos (TK-75).</summary>
public sealed class DeleteCategoryUseCase(ICategoryRepository categories, IMovementRepository movements)
{
    public async Task<DeleteCategoryResult> ExecuteAsync(Guid id, CancellationToken cancellationToken)
    {
        // Si justo entra un movimiento después de contar, la clave foránea impide borrarla.
        var movementCount = await movements.CountInCategoryAsync(id, cancellationToken);
        if (movementCount > 0)
        {
            return new DeleteCategoryResult(DeleteCategoryStatus.InUse, movementCount);
        }

        return await categories.DeleteAsync(id, cancellationToken)
            ? new DeleteCategoryResult(DeleteCategoryStatus.Deleted)
            : new DeleteCategoryResult(DeleteCategoryStatus.NotFound);
    }
}

public enum DeleteCategoryStatus
{
    Deleted,

    /// <summary>No existe o es de otro tenant.</summary>
    NotFound,

    /// <summary>Tiene movimientos, así que no se elimina.</summary>
    InUse,
}

/// <param name="Status">Cómo terminó.</param>
/// <param name="MovementCount">Cuántos movimientos tiene, si está en uso.</param>
public sealed record DeleteCategoryResult(DeleteCategoryStatus Status, int MovementCount = 0);
