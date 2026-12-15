using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Design;
using Tuki.Finance.Application;

namespace Tuki.Finance.Infrastructure;

/// <summary>
/// Lo usa solo <c>dotnet ef migrations add</c>, para crear el contexto sin arrancar el servicio
/// ni conectarse a la base.
/// </summary>
public sealed class DesignTimeFinanceContextFactory : IDesignTimeDbContextFactory<FinanceContext>
{
    public FinanceContext CreateDbContext(string[] args)
    {
        var options = new DbContextOptionsBuilder<FinanceContext>();
        FinanceDatabase.Configure(options, "Host=localhost");
        return new FinanceContext(options.Options, new NoSession());
    }

    private sealed class NoSession : ITenantContext
    {
        public Guid TenantId => throw new InvalidOperationException("Sin sesión en tiempo de diseño.");
        public Guid UserId => throw new InvalidOperationException("Sin sesión en tiempo de diseño.");
    }
}
