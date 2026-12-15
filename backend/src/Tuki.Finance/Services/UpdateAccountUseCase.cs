using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>
/// Cambiar el nombre, el tipo y si la cuenta suma al saldo total (TK-70). El saldo inicial no se toca.
/// </summary>
public sealed class UpdateAccountUseCase(IAccountRepository accounts)
{
    public async Task<UpdateResult<AccountDetails>> ExecuteAsync(
        Guid id, string name, AccountKind kind, bool includeInTotal, CancellationToken cancellationToken)
    {
        var account = await accounts.FindAsync(id, cancellationToken);
        if (account is null)
        {
            return new UpdateResult<AccountDetails>(UpdateStatus.NotFound);
        }

        account.Name = name;
        account.Kind = kind;
        account.IncludeInTotal = includeInTotal;

        return await accounts.TryUpdateAsync(account, cancellationToken)
            ? new UpdateResult<AccountDetails>(UpdateStatus.Updated, AccountDetails.From(account))
            : new UpdateResult<AccountDetails>(UpdateStatus.DuplicateName);
    }
}
