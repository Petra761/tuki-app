namespace Tuki.Identity.Application;

/// <summary>Ver el perfil de la persona autenticada (TK-85).</summary>
public sealed class GetProfileUseCase(ITenantContext session, IUserRepository users)
{
    /// <returns>El perfil, o nulo si el usuario del token ya no existe en su tenant.</returns>
    public async Task<UserProfile?> ExecuteAsync(CancellationToken cancellationToken)
    {
        var user = await users.FindByIdAsync(session.UserId, cancellationToken);
        return user is null ? null : UserProfile.From(user);
    }
}
