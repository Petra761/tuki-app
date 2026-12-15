using Microsoft.EntityFrameworkCore;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Infrastructure;

public sealed class AccountRepository(FinanceContext db) : IAccountRepository
{
    public async Task<IReadOnlyList<Account>> ListActiveAsync(CancellationToken cancellationToken) =>
        await db.Accounts
            .AsNoTracking()
            .Where(account => account.ArchivedAt == null)
            .ToListAsync(cancellationToken);

    public Task<Account?> FindAsync(Guid id, CancellationToken cancellationToken) =>
        db.Accounts.SingleOrDefaultAsync(account => account.Id == id, cancellationToken);

    public Task<bool> TryAddAsync(Account account, CancellationToken cancellationToken)
    {
        db.Accounts.Add(account);
        return TryUpdateAsync(account, cancellationToken);
    }

    public Task<bool> TryUpdateAsync(Account account, CancellationToken cancellationToken) =>
        db.TrySaveUniqueNameAsync(account, FinanceContext.UniqueActiveNameIndex, cancellationToken);
}
