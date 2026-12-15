namespace Tuki.Finance.Application;

/// <summary>Ver mi saldo total (TK-82): las cuentas activas que la persona incluye, también las negativas.</summary>
public sealed class GetTotalBalanceUseCase(ITenantSeeder seeder, IAccountRepository accounts)
{
    /// <returns>El saldo total en centavos.</returns>
    public async Task<long> ExecuteAsync(CancellationToken cancellationToken)
    {
        await seeder.EnsureSeededAsync(cancellationToken);
        var active = await accounts.ListActiveAsync(cancellationToken);

        return active
            .Select(AccountDetails.From)
            .Where(account => account.IncludeInTotal)
            .Sum(account => account.BalanceCents);
    }
}
