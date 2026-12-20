namespace Tuki.Identity.Application;

public interface IGoogleTokenValidator
{
    /// <returns>Los datos que Google firmó, o nulo si el token no es válido para Tuki.</returns>
    Task<GoogleIdentity?> ValidateAsync(string idToken, CancellationToken cancellationToken);
}

/// <param name="Email">Correo de la cuenta de Google.</param>
/// <param name="EmailVerified">Si Google verificó que la persona es dueña del correo.</param>
/// <param name="Name">Nombre de la cuenta de Google, si lo da.</param>
public sealed record GoogleIdentity(string Email, bool EmailVerified, string? Name);
