extern alias finance;

using finance::Tuki.Finance.Application;
using finance::Tuki.Finance.Domain;

namespace Tuki.Tests.Finance;

public sealed class SyncUseCaseTests
{
    private static readonly DateTimeOffset Now = new(2026, 12, 22, 10, 0, 0, TimeSpan.Zero);

    private readonly FakeSession _session = new();
    private readonly FakeSeeder _seeder = new();
    private readonly FakeAccounts _accounts = new();
    private readonly FakeCategories _categories = new();
    private readonly FakeMovements _movements = new();

    private FakeSnapshotReader SnapshotReader => new(_accounts, _categories, _movements);
    private GetSyncSnapshotUseCase GetSnapshot =>
        new(_seeder, SnapshotReader, _categories, _movements, new FixedTime());
    private ApplySyncBatchUseCase ApplyBatch =>
        new(
            _session,
            _seeder,
            _accounts,
            _categories,
            _movements,
            new MovementRules(_accounts, _categories, new FixedTime()),
            GetSnapshot,
            new FixedTime()
        );

    [Fact]
    public async Task Apply_follows_the_client_order_and_preserves_client_ids()
    {
        var accountId = Guid.NewGuid();
        var categoryId = Guid.NewGuid();
        var movementId = Guid.NewGuid();

        var batch = new[]
        {
            new SyncOperationInput(
                Guid.NewGuid(),
                SyncEntityType.Account,
                SyncAction.Create,
                accountId,
                "Billetera",
                "cash",
                10_000,
                true,
                null,
                null,
                null,
                null,
                null,
                null,
                null
            ),
            new SyncOperationInput(
                Guid.NewGuid(),
                SyncEntityType.Category,
                SyncAction.Create,
                categoryId,
                "Comida",
                null,
                null,
                null,
                "expense",
                "soup",
                null,
                null,
                null,
                null,
                null
            ),
            new SyncOperationInput(
                Guid.NewGuid(),
                SyncEntityType.Movement,
                SyncAction.Create,
                movementId,
                null,
                null,
                null,
                null,
                "expense",
                null,
                2_500,
                new DateOnly(2026, 12, 22),
                "Almuerzo",
                accountId,
                categoryId
            ),
        };

        var outcome = await ApplyBatch.ExecuteAsync(batch, default);

        Assert.True(_seeder.WasCalled);
        Assert.All(outcome.Results, result => Assert.Equal(SyncOperationStatus.Applied, result.Status));
        var account = Assert.Single(outcome.Snapshot.Accounts);
        Assert.Equal(accountId, account.Id);
        Assert.Equal(7_500, account.BalanceCents);
        Assert.Equal(categoryId, Assert.Single(outcome.Snapshot.Categories).Id);
        Assert.Equal(1, Assert.Single(outcome.Snapshot.Categories).MonthMovementCount);
        Assert.Equal(movementId, Assert.Single(outcome.Snapshot.Movements).Id);
    }

    [Fact]
    public async Task Apply_is_idempotent_when_retrying_the_same_create_operations()
    {
        var accountId = Guid.NewGuid();
        var create = new SyncOperationInput(
            Guid.NewGuid(),
            SyncEntityType.Account,
            SyncAction.Create,
            accountId,
            "Efectivo",
            "cash",
            5_000,
            true,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );

        var first = await ApplyBatch.ExecuteAsync([create], default);
        var second = await ApplyBatch.ExecuteAsync([create], default);

        Assert.Equal(SyncOperationStatus.Applied, Assert.Single(first.Results).Status);
        Assert.Equal(SyncOperationStatus.Applied, Assert.Single(second.Results).Status);
        Assert.Single(_accounts.Items);
    }

    [Fact]
    public async Task Delete_category_in_use_returns_conflict_without_deleting()
    {
        var accountId = Guid.NewGuid();
        var categoryId = Guid.NewGuid();
        _accounts.Items.Add(
            new Account
            {
                Id = accountId,
                TenantId = _session.TenantId,
                Name = "Efectivo",
                Kind = AccountKind.Cash,
                InitialBalanceCents = 0,
                CreatedAt = Now,
            }
        );
        _categories.Items.Add(
            new Category
            {
                Id = categoryId,
                TenantId = _session.TenantId,
                Name = "Transporte",
                Type = MovementType.Expense,
                Icon = "bus",
                CreatedAt = Now,
            }
        );
        _movements.Items.Add(
            new Movement
            {
                Id = Guid.NewGuid(),
                TenantId = _session.TenantId,
                Type = MovementType.Expense,
                AmountCents = 500,
                Date = new DateOnly(2026, 12, 22),
                AccountId = accountId,
                CategoryId = categoryId,
                CreatedAt = Now,
            }
        );

        var deleteOp = new SyncOperationInput(
            Guid.NewGuid(),
            SyncEntityType.Category,
            SyncAction.Delete,
            categoryId,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );

        var outcome = await ApplyBatch.ExecuteAsync([deleteOp], default);
        var result = Assert.Single(outcome.Results);

        Assert.Equal(SyncOperationStatus.Conflict, result.Status);
        Assert.Equal("category_in_use", result.ErrorCode);
        Assert.Single(_categories.Items);
    }

    [Fact]
    public async Task Movement_registered_before_archiving_its_account_is_applied()
    {
        var account = ActiveAccount("Efectivo");
        _accounts.Items.Add(account);
        var category = ExpenseCategory("Comida");
        _categories.Items.Add(category);
        var movementId = Guid.NewGuid();

        var outcome = await ApplyBatch.ExecuteAsync(
            [
                Operation(SyncEntityType.Movement, SyncAction.Create, movementId) with
                {
                    Type = "expense",
                    AmountCents = 2_500,
                    Date = new DateOnly(2026, 12, 22),
                    AccountId = account.Id,
                    CategoryId = category.Id,
                },
                Operation(SyncEntityType.Account, SyncAction.Archive, account.Id),
            ],
            default
        );

        Assert.All(outcome.Results, result => Assert.Equal(SyncOperationStatus.Applied, result.Status));
        Assert.Equal(movementId, Assert.Single(_movements.Items).Id);
        Assert.NotNull(account.ArchivedAt);
    }

    [Fact]
    public async Task Category_deleted_after_its_last_movement_is_applied()
    {
        var account = ActiveAccount("Efectivo");
        _accounts.Items.Add(account);
        var category = ExpenseCategory("Comida");
        _categories.Items.Add(category);
        var movement = new Movement
        {
            Id = Guid.NewGuid(),
            TenantId = _session.TenantId,
            Type = MovementType.Expense,
            AmountCents = 500,
            Date = new DateOnly(2026, 12, 22),
            AccountId = account.Id,
            CategoryId = category.Id,
            CreatedAt = Now,
        };
        _movements.Items.Add(movement);

        var outcome = await ApplyBatch.ExecuteAsync(
            [
                Operation(SyncEntityType.Movement, SyncAction.Delete, movement.Id),
                Operation(SyncEntityType.Category, SyncAction.Delete, category.Id),
            ],
            default
        );

        Assert.All(outcome.Results, result => Assert.Equal(SyncOperationStatus.Applied, result.Status));
        Assert.Empty(_categories.Items);
    }

    private Account ActiveAccount(string name) =>
        new()
        {
            Id = Guid.NewGuid(),
            TenantId = _session.TenantId,
            Name = name,
            Kind = AccountKind.Cash,
            InitialBalanceCents = 0,
            CreatedAt = Now,
        };

    private Category ExpenseCategory(string name) =>
        new()
        {
            Id = Guid.NewGuid(),
            TenantId = _session.TenantId,
            Name = name,
            Type = MovementType.Expense,
            Icon = "soup",
            CreatedAt = Now,
        };

    private static SyncOperationInput Operation(SyncEntityType entity, SyncAction action, Guid entityId) =>
        new(Guid.NewGuid(), entity, action, entityId, null, null, null, null, null, null, null, null, null, null, null);

    [Fact]
    public async Task Snapshot_includes_archived_accounts_and_all_movements()
    {
        var account = new Account
        {
            Id = Guid.NewGuid(),
            TenantId = _session.TenantId,
            Name = "Vieja",
            Kind = AccountKind.Card,
            InitialBalanceCents = 2_000,
            CreatedAt = Now,
        };
        account.Archive(Now);
        _accounts.Items.Add(account);

        var category = new Category
        {
            Id = Guid.NewGuid(),
            TenantId = _session.TenantId,
            Name = "Sueldo",
            Type = MovementType.Income,
            Icon = "coin",
            CreatedAt = Now,
        };
        _categories.Items.Add(category);

        _movements.Items.Add(
            new Movement
            {
                Id = Guid.NewGuid(),
                TenantId = _session.TenantId,
                Type = MovementType.Income,
                AmountCents = 10_000,
                Date = new DateOnly(2026, 12, 20),
                AccountId = account.Id,
                CategoryId = category.Id,
                CreatedAt = Now,
            }
        );

        var snapshot = await GetSnapshot.ExecuteAsync(default);

        var item = Assert.Single(snapshot.Accounts);
        Assert.True(item.Archived);
        Assert.Equal(12_000, item.BalanceCents);
        Assert.Single(snapshot.Movements);
    }

    private sealed class FakeSession : ITenantContext
    {
        public Guid TenantId { get; } = Guid.NewGuid();
        public Guid UserId { get; } = Guid.NewGuid();
    }

    private sealed class FakeSeeder : ITenantSeeder
    {
        public bool WasCalled { get; private set; }

        public Task EnsureSeededAsync(CancellationToken cancellationToken)
        {
            WasCalled = true;
            return Task.CompletedTask;
        }
    }

    private sealed class FixedTime : TimeProvider
    {
        public override DateTimeOffset GetUtcNow() => Now;
    }

    private sealed class FakeAccounts : IAccountRepository
    {
        public List<Account> Items { get; } = [];

        public Task<IReadOnlyList<Account>> ListActiveAsync(CancellationToken cancellationToken) =>
            Task.FromResult<IReadOnlyList<Account>>(Items.Where(a => a.ArchivedAt is null).ToList());

        public Task<Account?> FindAsync(Guid id, CancellationToken cancellationToken) =>
            Task.FromResult(Items.SingleOrDefault(a => a.Id == id));

        public Task<bool> TryAddAsync(Account account, CancellationToken cancellationToken)
        {
            if (Items.Any(a => a.ArchivedAt is null && a.NormalizedName == account.NormalizedName))
            {
                return Task.FromResult(false);
            }

            Items.Add(account);
            return Task.FromResult(true);
        }

        public Task<bool> TryUpdateAsync(Account account, CancellationToken cancellationToken)
        {
            if (
                account.ArchivedAt is null
                && Items.Any(a =>
                    a.Id != account.Id && a.ArchivedAt is null && a.NormalizedName == account.NormalizedName
                )
            )
            {
                return Task.FromResult(false);
            }

            return Task.FromResult(true);
        }
    }

    private sealed class FakeCategories : ICategoryRepository
    {
        public List<Category> Items { get; } = [];

        public Task<IReadOnlyList<Category>> ListAsync(MovementType? type, CancellationToken cancellationToken) =>
            Task.FromResult<IReadOnlyList<Category>>(Items.Where(c => type is null || c.Type == type).ToList());

        public Task<Category?> FindAsync(Guid id, CancellationToken cancellationToken) =>
            Task.FromResult(Items.SingleOrDefault(c => c.Id == id));

        public Task<bool> TryAddAsync(Category category, CancellationToken cancellationToken)
        {
            if (Items.Any(c => c.Type == category.Type && c.NormalizedName == category.NormalizedName))
            {
                return Task.FromResult(false);
            }

            Items.Add(category);
            return Task.FromResult(true);
        }

        public Task<bool> TryUpdateAsync(Category category, CancellationToken cancellationToken)
        {
            if (
                Items.Any(c =>
                    c.Id != category.Id && c.Type == category.Type && c.NormalizedName == category.NormalizedName
                )
            )
            {
                return Task.FromResult(false);
            }

            return Task.FromResult(true);
        }

        public Task<bool> DeleteAsync(Guid id, CancellationToken cancellationToken) =>
            Task.FromResult(Items.RemoveAll(c => c.Id == id) == 1);
    }

    private sealed class FakeSnapshotReader(FakeAccounts accounts, FakeCategories categories, FakeMovements movements)
        : ISyncSnapshotReader
    {
        public Task<IReadOnlyList<Account>> ListAllAccountsAsync(CancellationToken cancellationToken) =>
            Task.FromResult<IReadOnlyList<Account>>(accounts.Items.ToList());

        public Task<IReadOnlyList<MovementDetails>> ListAllMovementsAsync(CancellationToken cancellationToken) =>
            Task.FromResult<IReadOnlyList<MovementDetails>>(
                movements
                    .Items.Select(m =>
                        MovementDetails.From(
                            m,
                            accounts.Items.Single(a => a.Id == m.AccountId),
                            categories.Items.Single(c => c.Id == m.CategoryId)
                        )
                    )
                    .ToList()
            );
    }
}
