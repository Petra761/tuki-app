using Microsoft.EntityFrameworkCore;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Infrastructure;

public sealed class MovementRepository(FinanceContext db) : IMovementRepository
{
    public Task AddAsync(Movement movement, CancellationToken cancellationToken)
    {
        db.Movements.Add(movement);
        return db.SaveChangesAsync(cancellationToken);
    }

    public async Task<IReadOnlyList<MovementDetails>> ListAsync(
        MovementFilter filter, CancellationToken cancellationToken)
    {
        var rows =
            from movement in db.Movements
            join account in db.Accounts on movement.AccountId equals account.Id
            join category in db.Categories on movement.CategoryId equals category.Id
            where filter.AccountId == null ? account.ArchivedAt == null : account.Id == filter.AccountId
            where filter.From == null || movement.Date >= filter.From
            where filter.To == null || movement.Date <= filter.To
            where filter.Type == null || movement.Type == filter.Type
            orderby movement.Date descending, movement.CreatedAt descending, movement.Id descending
            select new MovementDetails(
                movement.Id,
                movement.Type,
                movement.AmountCents,
                movement.Date,
                movement.Note,
                account.Id,
                account.Name,
                category.Id,
                category.Name,
                category.Icon,
                movement.CreatedAt);

        return await rows.Take(filter.Limit).ToListAsync(cancellationToken);
    }
}
