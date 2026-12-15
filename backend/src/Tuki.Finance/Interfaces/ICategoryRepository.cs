using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Categorías del tenant de la sesión: nunca devuelve las de otro.</summary>
public interface ICategoryRepository
{
    /// <param name="type">Solo las de ese tipo; nulo trae las dos.</param>
    /// <param name="cancellationToken">Cancela la consulta.</param>
    Task<IReadOnlyList<Category>> ListAsync(MovementType? type, CancellationToken cancellationToken);

    Task<Category?> FindAsync(Guid id, CancellationToken cancellationToken);

    /// <returns>Falso si ya hay otra del mismo tipo con ese nombre; en ese caso no guarda nada.</returns>
    Task<bool> TryAddAsync(Category category, CancellationToken cancellationToken);

    /// <summary>Guarda los cambios de una categoría obtenida con <see cref="FindAsync"/>.</summary>
    /// <returns>Falso si ya hay otra del mismo tipo con ese nombre; en ese caso no guarda nada.</returns>
    Task<bool> TryUpdateAsync(Category category, CancellationToken cancellationToken);

    /// <returns>Falso si no existe en el tenant.</returns>
    Task<bool> DeleteAsync(Guid id, CancellationToken cancellationToken);
}
