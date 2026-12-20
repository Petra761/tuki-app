using System.ComponentModel.DataAnnotations;

namespace Tuki.Identity.Api;

public sealed class GitHubLoginRequest
{
    [Required(ErrorMessage = "El código de GitHub es obligatorio.")]
    public string Code { get; init; } = "";

    /// <summary>La misma dirección de retorno que la app usó al pedir el código, si envió una.</summary>
    public string? RedirectUri { get; init; }
}
