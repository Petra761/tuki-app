using Microsoft.EntityFrameworkCore;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Infrastructure;

public sealed class CategoryRepository(FinanceContext db) : ICategoryRepository
{
    public async Task<IReadOnlyList<Category>> ListAsync(MovementType? type, CancellationToken cancellationToken) =>
        await db
            .Categories.AsNoTracking()
            .Where(category => type == null || category.Type == type)
            .ToListAsync(cancellationToken);

    public Task<Category?> FindAsync(Guid id, CancellationToken cancellationToken) =>
        db.Categories.SingleOrDefaultAsync(category => category.Id == id, cancellationToken);

    public Task<bool> TryAddAsync(Category category, CancellationToken cancellationToken)
    {
        db.Categories.Add(category);
        return TryUpdateAsync(category, cancellationToken);
    }

    public Task<bool> TryUpdateAsync(Category category, CancellationToken cancellationToken) =>
        db.TrySaveUniqueNameAsync(category, FinanceContext.UniqueCategoryNameIndex, cancellationToken);

    public async Task<bool> DeleteAsync(Guid id, CancellationToken cancellationToken) =>
        await db.Categories.Where(category => category.Id == id).ExecuteDeleteAsync(cancellationToken) == 1;
}
