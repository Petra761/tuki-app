using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Cuentas del tenant de la sesión: nunca devuelve las de otro.</summary>
public interface IAccountRepository
{
    Task<IReadOnlyList<Account>> ListActiveAsync(CancellationToken cancellationToken);

    /// <returns>Falso si ya hay otra cuenta activa con ese nombre; en ese caso no guarda nada.</returns>
    Task<bool> TryAddAsync(Account account, CancellationToken cancellationToken);
}
