using Microsoft.EntityFrameworkCore;
using Tuki.Identity.Application;
using Tuki.Identity.Domain;

namespace Tuki.Identity.Infrastructure;

public sealed class UserRepository(IdentityContext db) : IUserRepository
{
    public Task<User?> FindByEmailForLoginAsync(string normalizedEmail, CancellationToken cancellationToken) =>
        db.Users
            .IgnoreQueryFilters()
            .AsNoTracking()
            .SingleOrDefaultAsync(u => u.Email == normalizedEmail, cancellationToken);

    public Task<User?> FindByIdAsync(Guid id, CancellationToken cancellationToken) =>
        db.Users
            .AsNoTracking()
            .SingleOrDefaultAsync(u => u.Id == id, cancellationToken);
}
