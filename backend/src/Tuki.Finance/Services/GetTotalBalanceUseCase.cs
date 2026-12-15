namespace Tuki.Finance.Application;

/// <summary>Ver mi saldo total (TK-82): las cuentas activas que la persona incluye, también las negativas.</summary>
public sealed class GetTotalBalanceUseCase(ListAccountsUseCase listAccounts)
{
    /// <returns>El saldo total en centavos.</returns>
    public async Task<long> ExecuteAsync(CancellationToken cancellationToken)
    {
        var accounts = await listAccounts.ExecuteAsync(cancellationToken);
        return accounts.Where(account => account.IncludeInTotal).Sum(account => account.BalanceCents);
    }
}
