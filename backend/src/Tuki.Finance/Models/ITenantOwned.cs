namespace Tuki.Finance.Domain;

/// <summary>Dato que pertenece a un tenant. La base de datos solo devuelve los del tenant de la sesión.</summary>
public interface ITenantOwned
{
    Guid TenantId { get; }
}
