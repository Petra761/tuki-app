using Microsoft.EntityFrameworkCore;
using Npgsql;
using Tuki.Identity.Application;
using Tuki.Identity.Domain;

namespace Tuki.Identity.Infrastructure;

public sealed class UserRepository(IdentityContext db) : IUserRepository
{
    public Task<User?> FindByEmailForLoginAsync(string normalizedEmail, CancellationToken cancellationToken) =>
        db
            .Users.IgnoreQueryFilters()
            .AsNoTracking()
            .SingleOrDefaultAsync(u => u.Email == normalizedEmail, cancellationToken);

    public Task<User?> FindByIdAsync(Guid id, CancellationToken cancellationToken) =>
        db.Users.AsNoTracking().SingleOrDefaultAsync(u => u.Id == id, cancellationToken);

    public async Task<bool> AddWithTenantAsync(Tenant tenant, User user, CancellationToken cancellationToken)
    {
        db.Tenants.Add(tenant);
        db.Users.Add(user);

        try
        {
            await db.SaveChangesAsync(cancellationToken);
            return true;
        }
        catch (DbUpdateException ex)
            when (ex.InnerException is PostgresException { SqlState: PostgresErrorCodes.UniqueViolation })
        {
            db.ChangeTracker.Clear();
            return false;
        }
    }
}
