using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Foto completa del tenant para poblar o refrescar la base local de la app.</summary>
public sealed record SyncSnapshot(
    DateTimeOffset ServerTime,
    IReadOnlyList<AccountDetails> Accounts,
    IReadOnlyList<CategoryDetails> Categories,
    IReadOnlyList<MovementDetails> Movements
);

/// <summary>Entrega cuentas (activas y archivadas), categorías y movimientos del tenant en una llamada.</summary>
public sealed class GetSyncSnapshotUseCase(
    ITenantSeeder seeder,
    ISyncSnapshotReader reader,
    ICategoryRepository categories,
    IMovementRepository movements,
    TimeProvider time
)
{
    public async Task<SyncSnapshot> ExecuteAsync(CancellationToken cancellationToken)
    {
        await seeder.EnsureSeededAsync(cancellationToken);

        var now = time.GetUtcNow();
        var today = BoliviaCalendar.Today(now);
        var firstDayOfMonth = new DateOnly(today.Year, today.Month, 1);

        var allAccounts = await reader.ListAllAccountsAsync(cancellationToken);
        var netByAccount = await movements.GetNetCentsByAccountAsync(cancellationToken);
        var allCategories = await categories.ListAsync(type: null, cancellationToken);
        var countsByCategory = await movements.CountByCategorySinceAsync(firstDayOfMonth, cancellationToken);
        var allMovements = await reader.ListAllMovementsAsync(cancellationToken);

        var accountDetails = allAccounts
            .Select(account => AccountDetails.From(account, netByAccount.GetValueOrDefault(account.Id)))
            .ToList();

        var categoryDetails = allCategories
            .Select(category => CategoryDetails.From(category, countsByCategory.GetValueOrDefault(category.Id)))
            .ToList();

        return new SyncSnapshot(now, accountDetails, categoryDetails, allMovements);
    }
}
