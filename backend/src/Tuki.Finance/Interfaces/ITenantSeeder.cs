namespace Tuki.Finance.Application;

public interface ITenantSeeder
{
    /// <summary>
    /// Crea los datos semilla del tenant de la sesión si todavía no los tiene. Finance no se
    /// entera de cuándo Identity crea un tenant, así que cada caso de uso lo llama al empezar.
    /// </summary>
    Task EnsureSeededAsync(CancellationToken cancellationToken);
}
