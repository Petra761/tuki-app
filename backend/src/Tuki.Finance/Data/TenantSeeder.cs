using Microsoft.EntityFrameworkCore;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Infrastructure;

public sealed class TenantSeeder(FinanceContext db, ITenantContext session, TimeProvider time) : ITenantSeeder
{
    public async Task EnsureSeededAsync(CancellationToken cancellationToken)
    {
        if (await db.TenantSeeds.AnyAsync(seed => seed.Version >= TenantSeed.CurrentVersion, cancellationToken))
        {
            return;
        }

        var now = time.GetUtcNow();
        await using var transaction = await db.Database.BeginTransactionAsync(cancellationToken);

        // Si la app hace varias peticiones a la vez, solo una inserta o avanza la marca y crea los
        // datos; las demás esperan a que termine y encuentran la versión ya avanzada.
        await db.Database.ExecuteSqlAsync(
            $"INSERT INTO finance.tenant_seeds (tenant_id, version, seeded_at) VALUES ({session.TenantId}, 0, {now}) ON CONFLICT DO NOTHING",
            cancellationToken
        );

        if (await TryAdvanceToAsync(TenantSeed.AccountsVersion, now, cancellationToken))
        {
            db.Accounts.AddRange(SeedAccounts.For(session.TenantId, now));
        }

        if (await TryAdvanceToAsync(TenantSeed.CategoriesVersion, now, cancellationToken))
        {
            db.Categories.AddRange(SeedCategories.For(session.TenantId, now));
        }

        await db.SaveChangesAsync(cancellationToken);
        await transaction.CommitAsync(cancellationToken);
    }

    /// <returns>Verdadero si esta petición es la que pasa al tenant a esa versión.</returns>
    private async Task<bool> TryAdvanceToAsync(int version, DateTimeOffset now, CancellationToken cancellationToken) =>
        await db
            .TenantSeeds.Where(seed => seed.Version == version - 1)
            .ExecuteUpdateAsync(
                seed => seed.SetProperty(s => s.Version, version).SetProperty(s => s.SeededAt, now),
                cancellationToken
            ) == 1;
}
