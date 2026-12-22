using Microsoft.EntityFrameworkCore;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Infrastructure;

public sealed class SyncSnapshotReader(FinanceContext db) : ISyncSnapshotReader
{
    public async Task<IReadOnlyList<Account>> ListAllAccountsAsync(CancellationToken cancellationToken) =>
        await db.Accounts.AsNoTracking().OrderBy(account => account.CreatedAt).ToListAsync(cancellationToken);

    public async Task<IReadOnlyList<MovementDetails>> ListAllMovementsAsync(CancellationToken cancellationToken) =>
        await (
            from movement in db.Movements
            join account in db.Accounts on movement.AccountId equals account.Id
            join category in db.Categories on movement.CategoryId equals category.Id
            orderby movement.Date descending, movement.CreatedAt descending, movement.Id descending
            select MovementDetails.From(movement, account, category)
        )
            .AsNoTracking()
            .ToListAsync(cancellationToken);
}
