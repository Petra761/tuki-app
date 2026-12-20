namespace Tuki.Identity.Application;

public interface IGoogleTokenValidator
{
    /// <returns>Los datos que Google firmó, o nulo si el token no es válido para Tuki.</returns>
    Task<ProviderIdentity?> ValidateAsync(string idToken, CancellationToken cancellationToken);
}

/// <summary>Lo que un proveedor de acceso (Google, GitHub) afirma de la persona.</summary>
/// <param name="Email">Correo de la cuenta en el proveedor.</param>
/// <param name="EmailVerified">Si el proveedor verificó que la persona es dueña del correo.</param>
/// <param name="Name">Nombre de la cuenta en el proveedor, si lo da.</param>
public sealed record ProviderIdentity(string Email, bool EmailVerified, string? Name);
