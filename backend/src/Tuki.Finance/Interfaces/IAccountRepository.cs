using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Cuentas del tenant de la sesión: nunca devuelve las de otro.</summary>
public interface IAccountRepository
{
    Task<IReadOnlyList<Account>> ListActiveAsync(CancellationToken cancellationToken);

    /// <returns>La cuenta, activa o archivada, o nulo si no existe en el tenant.</returns>
    Task<Account?> FindAsync(Guid id, CancellationToken cancellationToken);

    /// <returns>Falso si ya hay otra cuenta activa con ese nombre; en ese caso no guarda nada.</returns>
    Task<bool> TryAddAsync(Account account, CancellationToken cancellationToken);

    /// <summary>Guarda los cambios de una cuenta obtenida con <see cref="FindAsync"/>.</summary>
    /// <returns>Falso si ya hay otra cuenta activa con ese nombre; en ese caso no guarda nada.</returns>
    Task<bool> TryUpdateAsync(Account account, CancellationToken cancellationToken);
}
