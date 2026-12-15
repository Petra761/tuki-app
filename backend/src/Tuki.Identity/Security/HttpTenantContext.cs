using Tuki.Identity.Application;
using Tuki.ServiceDefaults;

namespace Tuki.Identity.Infrastructure;

/// <summary>Lee el tenant y el usuario de los claims del JWT ya validado.</summary>
public sealed class HttpTenantContext(IHttpContextAccessor accessor) : ITenantContext
{
    public Guid TenantId => ReadGuid(TukiClaims.TenantId);
    public Guid UserId => ReadGuid(TukiClaims.Subject);

    private Guid ReadGuid(string claimType)
    {
        var value = accessor.HttpContext?.User.FindFirst(claimType)?.Value;
        return Guid.TryParse(value, out var id)
            ? id
            : throw new InvalidOperationException($"La sesión no trae el claim {claimType}.");
    }
}
