using Tuki.Identity.Application;

namespace Tuki.Identity.Api;

/// <summary>Esquema Session del contrato.</summary>
public sealed record SessionResponse(string AccessToken, int ExpiresIn, UserResponse User)
{
    public static SessionResponse From(Session session) =>
        new(session.AccessToken, session.ExpiresInSeconds, UserResponse.From(session.User));
}

/// <summary>Esquema User del contrato.</summary>
public sealed record UserResponse(Guid Id, string Email, string? Name, string Plan)
{
    public static UserResponse From(UserProfile profile) =>
        new(profile.Id, profile.Email, profile.Name, profile.Plan);
}
