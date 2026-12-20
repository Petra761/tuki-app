using System.ComponentModel.DataAnnotations;

namespace Tuki.Identity.Api;

public sealed class GoogleLoginRequest
{
    [Required(ErrorMessage = "El token de Google es obligatorio.")]
    public string IdToken { get; init; } = "";
}
