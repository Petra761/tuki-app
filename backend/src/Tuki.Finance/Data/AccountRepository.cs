using Microsoft.EntityFrameworkCore;
using Npgsql;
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
        return TrySaveAsync(account, cancellationToken);
    }

    public Task<bool> TryUpdateAsync(Account account, CancellationToken cancellationToken) =>
        TrySaveAsync(account, cancellationToken);

    private async Task<bool> TrySaveAsync(Account account, CancellationToken cancellationToken)
    {
        try
        {
            await db.SaveChangesAsync(cancellationToken);
            return true;
        }
        catch (DbUpdateException error) when (IsDuplicateName(error))
        {
            // Lo decide el índice único y no una consulta previa: así tampoco se repite un
            // nombre cuando dos peticiones llegan a la vez.
            db.Entry(account).State = EntityState.Detached;
            return false;
        }
    }

    private static bool IsDuplicateName(DbUpdateException error) =>
        error.InnerException is PostgresException
        {
            SqlState: PostgresErrorCodes.UniqueViolation,
            ConstraintName: FinanceContext.UniqueActiveNameIndex,
        };
}
