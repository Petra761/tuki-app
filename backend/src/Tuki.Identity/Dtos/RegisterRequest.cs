using System.ComponentModel.DataAnnotations;

namespace Tuki.Identity.Api;

public sealed class RegisterRequest
{
    [Required(ErrorMessage = "El nombre es obligatorio.")]
    [StringLength(50, MinimumLength = 1, ErrorMessage = "El nombre admite hasta 50 caracteres.")]
    public string Name { get; init; } = "";

    [Required(ErrorMessage = "El correo es obligatorio.")]
    [EmailAddress(ErrorMessage = "El correo no es válido.")]
    [StringLength(254, ErrorMessage = "El correo es demasiado largo.")]
    public string Email { get; init; } = "";

    [Required(ErrorMessage = "La contraseña es obligatoria.")]
    [MinLength(8, ErrorMessage = "La contraseña necesita al menos 8 caracteres.")]
    public string Password { get; init; } = "";
}
