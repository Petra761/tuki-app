using Microsoft.EntityFrameworkCore;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Infrastructure;

public sealed class TenantSeeder(FinanceContext db, ITenantContext session, TimeProvider time) : ITenantSeeder
{
    public async Task EnsureSeededAsync(CancellationToken cancellationToken)
    {
        if (await db.TenantSeeds.AnyAsync(cancellationToken))
        {
            return;
        }

        var now = time.GetUtcNow();
        await using var transaction = await db.Database.BeginTransactionAsync(cancellationToken);

        // Si la app hace varias peticiones a la vez, solo una inserta la marca y crea los datos;
        // las demás esperan aquí a que termine y encuentran la marca puesta.
        var inserted = await db.Database.ExecuteSqlAsync(
            $"INSERT INTO finance.tenant_seeds (tenant_id, seeded_at) VALUES ({session.TenantId}, {now}) ON CONFLICT DO NOTHING",
            cancellationToken);

        if (inserted == 1)
        {
            db.Accounts.AddRange(SeedAccounts.For(session.TenantId, now));
            await db.SaveChangesAsync(cancellationToken);
        }

        await transaction.CommitAsync(cancellationToken);
    }
}
