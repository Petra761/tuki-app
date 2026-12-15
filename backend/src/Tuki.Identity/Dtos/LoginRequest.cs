using System.ComponentModel.DataAnnotations;

namespace Tuki.Identity.Api;

public sealed class LoginRequest
{
    [Required(ErrorMessage = "El correo es obligatorio.")]
    [EmailAddress(ErrorMessage = "El correo no es válido.")]
    public string Email { get; init; } = "";

    [Required(ErrorMessage = "La contraseña es obligatoria.")]
    public string Password { get; init; } = "";
}
