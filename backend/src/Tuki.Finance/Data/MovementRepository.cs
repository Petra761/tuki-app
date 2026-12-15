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

    public Task<long> GetNetCentsAsync(Guid accountId, CancellationToken cancellationToken) =>
        db.Movements
            .Where(movement => movement.AccountId == accountId)
            .SumAsync(
                movement => movement.Type == MovementType.Income ? movement.AmountCents : -movement.AmountCents,
                cancellationToken);

    public async Task<IReadOnlyDictionary<Guid, long>> GetNetCentsByAccountAsync(CancellationToken cancellationToken) =>
        await db.Movements
            .GroupBy(movement => movement.AccountId)
            .Select(group => new
            {
                AccountId = group.Key,
                NetCents = group.Sum(movement =>
                    movement.Type == MovementType.Income ? movement.AmountCents : -movement.AmountCents),
            })
            .ToDictionaryAsync(row => row.AccountId, row => row.NetCents, cancellationToken);

    public Task<int> CountInCategoryAsync(Guid categoryId, CancellationToken cancellationToken) =>
        db.Movements.CountAsync(movement => movement.CategoryId == categoryId, cancellationToken);

    public async Task<IReadOnlyDictionary<Guid, int>> CountByCategorySinceAsync(
        DateOnly firstDay, CancellationToken cancellationToken) =>
        await (
            from movement in db.Movements
            join account in db.Accounts on movement.AccountId equals account.Id
            where movement.Date >= firstDay && account.ArchivedAt == null
            group movement by movement.CategoryId into category
            select new { CategoryId = category.Key, Count = category.Count() })
            .ToDictionaryAsync(row => row.CategoryId, row => row.Count, cancellationToken);
}
