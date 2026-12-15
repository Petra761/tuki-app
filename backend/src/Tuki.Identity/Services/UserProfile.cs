using Tuki.Identity.Domain;

namespace Tuki.Identity.Application;

/// <summary>Lo que la app puede saber de la persona: nunca el hash de la contraseña.</summary>
public sealed record UserProfile(Guid Id, string Email, string? Name, string Plan)
{
    public static UserProfile From(User user) => new(user.Id, user.Email, user.Name, user.Plan);
}

public sealed record Session(string AccessToken, int ExpiresInSeconds, UserProfile User);
