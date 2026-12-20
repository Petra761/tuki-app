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
    private readonly List<User> _users = [.. users];

    public string? LastEmailSearched { get; private set; }
    public List<Tenant> AddedTenants { get; } = [];

    /// <summary>Simula que otra petición registró el correo justo antes de guardar.</summary>
    public bool RejectAdd { get; set; }

    public Task<bool> AddWithTenantAsync(Tenant tenant, User user, CancellationToken cancellationToken)
    {
        if (RejectAdd)
        {
            return Task.FromResult(false);
        }

        AddedTenants.Add(tenant);
        _users.Add(user);
        return Task.FromResult(true);
    }

    public User? Added => _users.Skip(users.Length).SingleOrDefault();

    public Task<User?> FindByEmailForLoginAsync(string normalizedEmail, CancellationToken cancellationToken)
    {
        LastEmailSearched = normalizedEmail;
        return Task.FromResult(_users.SingleOrDefault(u => u.Email == normalizedEmail));
    }

    public Task<User?> FindByIdAsync(Guid id, CancellationToken cancellationToken) =>
        Task.FromResult(_users.SingleOrDefault(u => u.Id == id));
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

internal sealed class FakeGoogle(ProviderIdentity? identity) : IGoogleTokenValidator
{
    public Task<ProviderIdentity?> ValidateAsync(string idToken, CancellationToken cancellationToken) =>
        Task.FromResult(idToken == "token-valido" ? identity : null);
}

public sealed class RegisterUseCaseTests
{
    private static readonly User Ana = new()
    {
        Id = Guid.NewGuid(),
        TenantId = Guid.NewGuid(),
        Email = "ana@tuki.test",
        PasswordHash = "hash:secreta",
    };

    private readonly FakeUsers _users = new(Ana);
    private readonly RegisterUseCase _register;

    public RegisterUseCaseTests() =>
        _register = new RegisterUseCase(_users, new FakeHasher(), new FakeTokens(), TimeProvider.System);

    [Fact]
    public async Task A_new_email_creates_a_user_with_its_own_tenant_and_returns_the_session()
    {
        var session = await _register.ExecuteAsync(" Carla ", " Carla@Tuki.Test ", "clave1234", CancellationToken.None);

        Assert.NotNull(session);
        var user = Assert.IsType<User>(_users.Added);
        Assert.Equal("carla@tuki.test", user.Email);
        Assert.Equal("Carla", user.Name);
        Assert.Equal("hash:clave1234", user.PasswordHash);
        Assert.Equal(Assert.Single(_users.AddedTenants).Id, user.TenantId);
        Assert.NotEqual(Ana.TenantId, user.TenantId);
        Assert.Equal($"token-de-{user.Id}", session.AccessToken);
        Assert.Equal(user.Id, session.User.Id);
    }

    [Fact]
    public async Task An_existing_email_returns_no_session_and_creates_nothing()
    {
        var session = await _register.ExecuteAsync("Otra", "ANA@tuki.test", "clave1234", CancellationToken.None);

        Assert.Null(session);
        Assert.Null(_users.Added);
    }

    [Fact]
    public async Task An_email_taken_by_a_concurrent_request_returns_no_session()
    {
        _users.RejectAdd = true;

        Assert.Null(await _register.ExecuteAsync("Carla", "carla@tuki.test", "clave1234", CancellationToken.None));
    }
}

public sealed class LoginWithGoogleUseCaseTests
{
    private static readonly User Ana = new()
    {
        Id = Guid.NewGuid(),
        TenantId = Guid.NewGuid(),
        Email = "ana@tuki.test",
        Name = "Ana",
        PasswordHash = "hash:secreta",
    };

    private static LoginWithGoogleUseCase Build(FakeUsers users, ProviderIdentity? identity) =>
        new(new FakeGoogle(identity), users, new FakeTokens(), TimeProvider.System);

    [Fact]
    public async Task An_invalid_token_returns_no_session()
    {
        var users = new FakeUsers(Ana);
        var google = Build(users, new ProviderIdentity("ana@tuki.test", true, "Ana"));

        Assert.Null(await google.ExecuteAsync("token-falso", CancellationToken.None));
    }

    [Fact]
    public async Task An_unverified_email_returns_no_session_even_if_the_user_exists()
    {
        var users = new FakeUsers(Ana);
        var google = Build(users, new ProviderIdentity("ana@tuki.test", false, "Ana"));

        Assert.Null(await google.ExecuteAsync("token-valido", CancellationToken.None));
    }

    [Fact]
    public async Task A_known_email_enters_the_existing_account()
    {
        var users = new FakeUsers(Ana);
        var google = Build(users, new ProviderIdentity("Ana@Tuki.Test", true, "Ana Google"));

        var session = await google.ExecuteAsync("token-valido", CancellationToken.None);

        Assert.Equal(Ana.Id, session!.User.Id);
        Assert.Empty(users.AddedTenants);
    }

    [Fact]
    public async Task The_first_time_creates_a_user_without_password_and_its_tenant()
    {
        var users = new FakeUsers(Ana);
        var google = Build(users, new ProviderIdentity("Carla@Tuki.Test", true, "Carla"));

        var session = await google.ExecuteAsync("token-valido", CancellationToken.None);

        var user = Assert.IsType<User>(users.Added);
        Assert.Equal("carla@tuki.test", user.Email);
        Assert.Null(user.PasswordHash);
        Assert.Equal(Assert.Single(users.AddedTenants).Id, user.TenantId);
        Assert.Equal(user.Id, session!.User.Id);
    }

    [Fact]
    public async Task A_missing_name_falls_back_to_the_email_for_the_tenant_name()
    {
        var users = new FakeUsers();
        var google = Build(users, new ProviderIdentity("sin.nombre@tuki.test", true, null));

        await google.ExecuteAsync("token-valido", CancellationToken.None);

        Assert.Null(users.Added!.Name);
        Assert.Equal("Hogar de sin.nombre", Assert.Single(users.AddedTenants).Name);
    }
}

internal sealed class FakeGitHub(ProviderIdentity? identity) : IGitHubCodeExchanger
{
    public string? LastRedirectUri { get; private set; }

    public Task<ProviderIdentity?> ExchangeAsync(string code, string? redirectUri, CancellationToken cancellationToken)
    {
        LastRedirectUri = redirectUri;
        return Task.FromResult(code == "codigo-valido" ? identity : null);
    }
}

public sealed class LoginWithGitHubUseCaseTests
{
    private static readonly User Ana = new()
    {
        Id = Guid.NewGuid(),
        TenantId = Guid.NewGuid(),
        Email = "ana@tuki.test",
        PasswordHash = "hash:secreta",
    };

    [Fact]
    public async Task An_invalid_code_returns_no_session()
    {
        var github = new LoginWithGitHubUseCase(
            new FakeGitHub(new ProviderIdentity("ana@tuki.test", true, "Ana")),
            new FakeUsers(Ana),
            new FakeTokens(),
            TimeProvider.System
        );

        Assert.Null(await github.ExecuteAsync("codigo-falso", null, CancellationToken.None));
    }

    [Fact]
    public async Task A_known_email_enters_the_existing_account_and_forwards_the_redirect_uri()
    {
        var exchanger = new FakeGitHub(new ProviderIdentity("Ana@tuki.test", true, "Ana"));
        var github = new LoginWithGitHubUseCase(exchanger, new FakeUsers(Ana), new FakeTokens(), TimeProvider.System);

        var session = await github.ExecuteAsync("codigo-valido", "tuki://oauth/github", CancellationToken.None);

        Assert.Equal(Ana.Id, session!.User.Id);
        Assert.Equal("tuki://oauth/github", exchanger.LastRedirectUri);
    }

    [Fact]
    public async Task The_first_time_creates_the_user_and_its_tenant()
    {
        var users = new FakeUsers(Ana);
        var github = new LoginWithGitHubUseCase(
            new FakeGitHub(new ProviderIdentity("nuevo@tuki.test", true, "Nuevo")),
            users,
            new FakeTokens(),
            TimeProvider.System
        );

        var session = await github.ExecuteAsync("codigo-valido", null, CancellationToken.None);

        Assert.Equal(users.Added!.Id, session!.User.Id);
        Assert.Single(users.AddedTenants);
        Assert.Null(users.Added.PasswordHash);
    }
}
