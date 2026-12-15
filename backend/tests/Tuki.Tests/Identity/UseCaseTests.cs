extern alias identity;

using identity::Tuki.Identity.Application;
using identity::Tuki.Identity.Domain;

namespace Tuki.Tests.Identity;

/// <summary>Un test unitario por caso de uso, sin base de datos ni HTTP.</summary>
public sealed class LoginUseCaseTests
{
    private static readonly User Ana = new()
    {
        Id = Guid.NewGuid(),
        TenantId = Guid.NewGuid(),
        Email = "ana@tuki.test",
        Name = "Ana",
        PasswordHash = "hash:secreta",
    };

    private readonly FakeUsers _users = new(Ana);
    private readonly LoginUseCase _login;

    public LoginUseCaseTests() => _login = new LoginUseCase(_users, new FakeHasher(), new FakeTokens());

    [Fact]
    public async Task Correct_credentials_return_a_session_for_the_user()
    {
        var session = await _login.ExecuteAsync("ana@tuki.test", "secreta", CancellationToken.None);

        Assert.NotNull(session);
        Assert.Equal($"token-de-{Ana.Id}", session.AccessToken);
        Assert.Equal(new UserProfile(Ana.Id, Ana.Email, Ana.Name, "free"), session.User);
    }

    [Fact]
    public async Task The_email_is_searched_normalized()
    {
        await _login.ExecuteAsync("  ANA@Tuki.Test ", "secreta", CancellationToken.None);

        Assert.Equal("ana@tuki.test", _users.LastEmailSearched);
    }

    [Theory]
    [InlineData("ana@tuki.test", "otra")]
    [InlineData("nadie@tuki.test", "secreta")]
    public async Task Wrong_credentials_return_no_session(string email, string password)
    {
        Assert.Null(await _login.ExecuteAsync(email, password, CancellationToken.None));
    }

    [Fact]
    public async Task A_user_without_password_cannot_log_in_with_one()
    {
        var googleOnly = new User
        {
            Id = Guid.NewGuid(),
            TenantId = Guid.NewGuid(),
            Email = "g@tuki.test",
        };
        var login = new LoginUseCase(new FakeUsers(googleOnly), new FakeHasher(), new FakeTokens());

        Assert.Null(await login.ExecuteAsync("g@tuki.test", "", CancellationToken.None));
    }
}

public sealed class GetProfileUseCaseTests
{
    private static readonly User Ana = new()
    {
        Id = Guid.NewGuid(),
        TenantId = Guid.NewGuid(),
        Email = "ana@tuki.test",
        Name = "Ana",
    };

    [Fact]
    public async Task Returns_the_profile_of_the_session_user()
    {
        var useCase = new GetProfileUseCase(new FakeSession(Ana.Id), new FakeUsers(Ana));

        var profile = await useCase.ExecuteAsync(CancellationToken.None);

        Assert.Equal(new UserProfile(Ana.Id, Ana.Email, Ana.Name, "free"), profile);
    }

    [Fact]
    public async Task Returns_nothing_if_the_user_no_longer_exists()
    {
        var useCase = new GetProfileUseCase(new FakeSession(Guid.NewGuid()), new FakeUsers(Ana));

        Assert.Null(await useCase.ExecuteAsync(CancellationToken.None));
    }

    private sealed class FakeSession(Guid userId) : ITenantContext
    {
        public Guid TenantId => Guid.Empty;
        public Guid UserId => userId;
    }
}

internal sealed class FakeUsers(params User[] users) : IUserRepository
{
    public string? LastEmailSearched { get; private set; }

    public Task<User?> FindByEmailForLoginAsync(string normalizedEmail, CancellationToken cancellationToken)
    {
        LastEmailSearched = normalizedEmail;
        return Task.FromResult(users.SingleOrDefault(u => u.Email == normalizedEmail));
    }

    public Task<User?> FindByIdAsync(Guid id, CancellationToken cancellationToken) =>
        Task.FromResult(users.SingleOrDefault(u => u.Id == id));
}

internal sealed class FakeHasher : IPasswordHasher
{
    public string Hash(string password) => $"hash:{password}";

    public bool Verify(string hash, string password) => hash == Hash(password);
}

internal sealed class FakeTokens : ITokenIssuer
{
    public IssuedToken Issue(User user) => new($"token-de-{user.Id}", 60);
}
