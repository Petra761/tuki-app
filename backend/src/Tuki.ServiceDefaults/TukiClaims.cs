namespace Tuki.ServiceDefaults;

/// <summary>Claims que lleva el JWT de Tuki. Ver docs/api/contrato-de-api.md.</summary>
public static class TukiClaims
{
    public const string Subject = "sub";
    public const string TenantId = "tenant_id";
    public const string Email = "email";
    public const string Name = "name";
}
