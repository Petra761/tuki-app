namespace Tuki.Finance.Application;

/// <summary>Ver mis cuentas activas con su saldo (TK-68).</summary>
public sealed class ListAccountsUseCase(
    ITenantSeeder seeder,
    IAccountRepository accounts,
    IMovementRepository movements
)
{
    public async Task<IReadOnlyList<AccountDetails>> ExecuteAsync(CancellationToken cancellationToken)
    {
        await seeder.EnsureSeededAsync(cancellationToken);
        var active = await accounts.ListActiveAsync(cancellationToken);
        var netCents = await movements.GetNetCentsByAccountAsync(cancellationToken);

        return active
            .OrderBy(account => account.Kind)
            .ThenBy(account => account.Name, StringComparer.InvariantCultureIgnoreCase)
            .Select(account => AccountDetails.From(account, netCents.GetValueOrDefault(account.Id)))
            .ToList();
    }
}
