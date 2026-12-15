using Microsoft.AspNetCore.Identity;
using Tuki.Identity.Application;
using Tuki.Identity.Domain;
using AspNetPasswordHasher = Microsoft.AspNetCore.Identity.PasswordHasher<Tuki.Identity.Domain.User>;

namespace Tuki.Identity.Infrastructure;

/// <summary>Usa el algoritmo de ASP.NET Core Identity (PBKDF2 con sal), sin el resto de ese sistema.</summary>
public sealed class PasswordHasher : IPasswordHasher
{
    private static readonly User NoUser = new() { Email = "" };
    private readonly AspNetPasswordHasher _hasher = new();

    public string Hash(string password) => _hasher.HashPassword(NoUser, password);

    public bool Verify(string hash, string password) =>
        _hasher.VerifyHashedPassword(NoUser, hash, password) != PasswordVerificationResult.Failed;
}
