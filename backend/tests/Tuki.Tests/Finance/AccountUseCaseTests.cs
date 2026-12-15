extern alias finance;

using finance::Tuki.Finance.Application;
using finance::Tuki.Finance.Domain;

namespace Tuki.Tests.Finance;

public sealed class AccountUseCaseTests
{
    private static readonly DateTimeOffset Now = new(2026, 12, 15, 10, 0, 0, TimeSpan.Zero);

    private readonly FakeSession _session = new();
    private readonly FakeSeeder _seeder = new();
    private readonly FakeAccounts _accounts = new();

    private CreateAccountUseCase CreateAccount => new(_session, _seeder, _accounts, new FixedTime());
    private ListAccountsUseCase ListAccounts => new(_seeder, _accounts);
    private GetAccountUseCase GetAccount => new(_accounts);
    private UpdateAccountUseCase UpdateAccount => new(_accounts);
    private ArchiveAccountUseCase ArchiveAccount => new(_accounts, new FixedTime());

    [Fact]
    public async Task Create_saves_the_account_in_the_tenant_of_the_session()
    {
        var created = await CreateAccount.ExecuteAsync(" Ahorros ", AccountKind.Card, -2_500, default);

        var saved = Assert.Single(_accounts.Items);
        Assert.Equal(_session.TenantId, saved.TenantId);
        Assert.Equal("Ahorros", saved.Name);
        Assert.Equal(AccountKind.Card, saved.Kind);
        Assert.Equal(-2_500, saved.InitialBalanceCents);
        Assert.Equal(Now, saved.CreatedAt);
        Assert.NotNull(created);
        Assert.Equal(saved.Id, created.Id);
        Assert.Equal(-2_500, created.BalanceCents);
        Assert.True(_seeder.WasCalled);
    }

    [Fact]
    public async Task Create_with_a_repeated_name_returns_nothing()
    {
        await CreateAccount.ExecuteAsync("Ahorros", AccountKind.Cash, 0, default);

        Assert.Null(await CreateAccount.ExecuteAsync("ahorros", AccountKind.Card, 0, default));
        Assert.Single(_accounts.Items);
    }

    [Fact]
    public async Task List_seeds_the_tenant_and_orders_by_kind_and_name()
    {
        foreach (var (name, kind) in new[]
                 {
                     ("Papá", AccountKind.Person), ("Zeta", AccountKind.Cash), ("alfa", AccountKind.Cash),
                 })
        {
            await CreateAccount.ExecuteAsync(name, kind, 0, default);
        }

        _seeder.WasCalled = false;
        var listed = await ListAccounts.ExecuteAsync(default);

        Assert.Equal(["alfa", "Zeta", "Papá"], listed.Select(a => a.Name));
        Assert.True(_seeder.WasCalled);
    }

    [Fact]
    public async Task Get_returns_the_account_or_nothing()
    {
        var created = await CreateAccount.ExecuteAsync("Ahorros", AccountKind.Cash, 100, default);

        Assert.Equal(created, await GetAccount.ExecuteAsync(created!.Id, default));
        Assert.Null(await GetAccount.ExecuteAsync(Guid.NewGuid(), default));
    }

    [Fact]
    public async Task Update_changes_only_name_and_kind()
    {
        var created = await CreateAccount.ExecuteAsync("Ahorros", AccountKind.Cash, 100, default);

        var result = await UpdateAccount.ExecuteAsync(created!.Id, " Viaje ", AccountKind.Card, default);

        Assert.Equal(UpdateAccountStatus.Updated, result.Status);
        Assert.Equal(created with { Name = "Viaje", Kind = AccountKind.Card }, result.Account);
    }

    [Fact]
    public async Task Update_tells_apart_a_missing_account_from_a_repeated_name()
    {
        await CreateAccount.ExecuteAsync("Ahorros", AccountKind.Cash, 0, default);
        var other = await CreateAccount.ExecuteAsync("Viaje", AccountKind.Cash, 0, default);

        var missing = await UpdateAccount.ExecuteAsync(Guid.NewGuid(), "Otra", AccountKind.Cash, default);
        var repeated = await UpdateAccount.ExecuteAsync(other!.Id, "ahorros", AccountKind.Cash, default);

        Assert.Equal(new UpdateAccountResult(UpdateAccountStatus.NotFound), missing);
        Assert.Equal(new UpdateAccountResult(UpdateAccountStatus.DuplicateName), repeated);
    }

    [Fact]
    public async Task Archive_keeps_the_date_of_the_first_time()
    {
        var created = await CreateAccount.ExecuteAsync("Ahorros", AccountKind.Cash, 0, default);

        Assert.True(await ArchiveAccount.ExecuteAsync(created!.Id, default));
        Assert.Equal(Now, _accounts.Items[0].ArchivedAt);

        _accounts.Items[0].Archive(Now.AddDays(1));
        Assert.Equal(Now, _accounts.Items[0].ArchivedAt);
        Assert.False(await ArchiveAccount.ExecuteAsync(Guid.NewGuid(), default));
    }

    [Theory]
    [InlineData(AccountKind.Cash, "cash")]
    [InlineData(AccountKind.Card, "card")]
    [InlineData(AccountKind.DigitalWallet, "digital_wallet")]
    [InlineData(AccountKind.Person, "person")]
    public void Kind_codes_are_those_of_the_contract(AccountKind kind, string code)
    {
        Assert.Equal(code, kind.ToCode());
        Assert.Equal(kind, AccountKindCodes.FromCode(code));
    }

    private sealed class FakeSession : ITenantContext
    {
        public Guid TenantId { get; } = Guid.NewGuid();
        public Guid UserId { get; } = Guid.NewGuid();
    }

    private sealed class FakeSeeder : ITenantSeeder
    {
        public bool WasCalled { get; set; }

        public Task EnsureSeededAsync(CancellationToken cancellationToken)
        {
            WasCalled = true;
            return Task.CompletedTask;
        }
    }

    private sealed class FakeAccounts : IAccountRepository
    {
        public List<Account> Items { get; } = [];

        public Task<IReadOnlyList<Account>> ListActiveAsync(CancellationToken cancellationToken) =>
            Task.FromResult<IReadOnlyList<Account>>(Items);

        public Task<Account?> FindAsync(Guid id, CancellationToken cancellationToken) =>
            Task.FromResult(Items.SingleOrDefault(a => a.Id == id));

        public Task<bool> TryUpdateAsync(Account account, CancellationToken cancellationToken) =>
            Task.FromResult(!Items.Any(a => a.Id != account.Id && a.NormalizedName == account.NormalizedName));

        public Task<bool> TryAddAsync(Account account, CancellationToken cancellationToken)
        {
            if (Items.Any(a => a.NormalizedName == account.NormalizedName))
            {
                return Task.FromResult(false);
            }

            Items.Add(account);
            return Task.FromResult(true);
        }
    }

    private sealed class FixedTime : TimeProvider
    {
        public override DateTimeOffset GetUtcNow() => Now;
    }
}
