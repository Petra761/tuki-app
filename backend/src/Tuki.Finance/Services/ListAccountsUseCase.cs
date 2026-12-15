namespace Tuki.Finance.Application;

/// <summary>Ver mis cuentas activas con su saldo (TK-68).</summary>
public sealed class ListAccountsUseCase(ITenantSeeder seeder, IAccountRepository accounts)
{
    public async Task<IReadOnlyList<AccountDetails>> ExecuteAsync(CancellationToken cancellationToken)
    {
        await seeder.EnsureSeededAsync(cancellationToken);
        var active = await accounts.ListActiveAsync(cancellationToken);

        return active
            .OrderBy(account => account.Kind)
            .ThenBy(account => account.Name, StringComparer.InvariantCultureIgnoreCase)
            .Select(AccountDetails.From)
            .ToList();
    }
}
