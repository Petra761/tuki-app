using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Lectura completa del tenant para armar el snapshot de sincronización offline.</summary>
public interface ISyncSnapshotReader
{
    /// <summary>Devuelve todas las cuentas del tenant, activas y archivadas.</summary>
    Task<IReadOnlyList<Account>> ListAllAccountsAsync(CancellationToken cancellationToken);

    /// <summary>Devuelve todos los movimientos del tenant, ordenados del más reciente al más antiguo.</summary>
    Task<IReadOnlyList<MovementDetails>> ListAllMovementsAsync(CancellationToken cancellationToken);
}
