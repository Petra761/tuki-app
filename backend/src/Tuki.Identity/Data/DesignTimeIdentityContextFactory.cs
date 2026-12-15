using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Design;
using Tuki.Identity.Application;

namespace Tuki.Identity.Infrastructure;

/// <summary>
/// Lo usa solo <c>dotnet ef migrations add</c>, para crear el contexto sin arrancar el servicio
/// ni conectarse a la base.
/// </summary>
public sealed class DesignTimeIdentityContextFactory : IDesignTimeDbContextFactory<IdentityContext>
{
    public IdentityContext CreateDbContext(string[] args)
    {
        var options = new DbContextOptionsBuilder<IdentityContext>();
        IdentityDatabase.Configure(options, "Host=localhost");
        return new IdentityContext(options.Options, new NoSession());
    }

    private sealed class NoSession : ITenantContext
    {
        public Guid TenantId => throw new InvalidOperationException("Sin sesión en tiempo de diseño.");
        public Guid UserId => throw new InvalidOperationException("Sin sesión en tiempo de diseño.");
    }
}
