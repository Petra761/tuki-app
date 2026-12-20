namespace Tuki.Identity.Application;

public interface IGitHubCodeExchanger
{
    /// <summary>
    /// Cambia el código de autorización que GitHub dio a la app por los datos de la persona.
    /// </summary>
    /// <returns>Su correo principal verificado, o nulo si GitHub rechaza el código o no hay uno.</returns>
    Task<ProviderIdentity?> ExchangeAsync(string code, string? redirectUri, CancellationToken cancellationToken);
}
