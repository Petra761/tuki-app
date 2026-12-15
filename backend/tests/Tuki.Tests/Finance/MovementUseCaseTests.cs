extern alias finance;

using finance::Tuki.Finance.Application;
using finance::Tuki.Finance.Domain;

namespace Tuki.Tests.Finance;

public sealed class MovementUseCaseTests
{
    // 02:00 del 16 en UTC, pero todavía 22:00 del 15 en Bolivia.
    private static readonly DateTimeOffset Now = new(2026, 12, 16, 2, 0, 0, TimeSpan.Zero);
    private static readonly DateOnly Today = new(2026, 12, 15);

    private readonly FakeSession _session = new();
    private readonly FakeMovements _movements = new();
    private readonly Account _account = new() { Id = Guid.NewGuid(), Name = "Efectivo" };

    private readonly Category _category = new()
    {
        Id = Guid.NewGuid(),
        Name = "Comida",
        Type = MovementType.Expense,
        Icon = "bowl",
    };

    private MovementRules Rules => new(new OneAccount(_account), new OneCategory(_category), new FixedTime());
    private CreateMovementUseCase CreateMovement => new(_session, Rules, _movements, new FixedTime());
    private UpdateMovementUseCase UpdateMovement => new(Rules, _movements);
    private DeleteMovementUseCase DeleteMovement => new(_movements);

    private MovementData Valid => new(2_550, Today, "Almuerzo", _account.Id, _category.Id);

    private Task<SaveMovementResult> Create(MovementData data, MovementType type = MovementType.Expense) =>
        CreateMovement.ExecuteAsync(type, data, default);

    [Fact]
    public async Task Create_saves_the_movement_in_the_tenant_of_the_session()
    {
        var result = await Create(Valid);

        var saved = Assert.Single(_movements.Items);
        Assert.Equal(_session.TenantId, saved.TenantId);
        Assert.Empty(result.Errors);
        Assert.Equal(
            new MovementDetails(
                saved.Id,
                MovementType.Expense,
                2_550,
                Today,
                "Almuerzo",
                _account.Id,
                "Efectivo",
                _category.Id,
                "Comida",
                "bowl",
                Now
            ),
            result.Movement
        );
    }

    [Fact]
    public async Task Tomorrow_in_Bolivia_is_future_even_if_it_is_already_today_in_utc()
    {
        var result = await Create(Valid with { Date = Today.AddDays(1) });

        Assert.Equal([MovementError.FutureDate], result.Errors);
        Assert.Null(result.Movement);
        Assert.Empty(_movements.Items);
    }

    [Fact]
    public async Task An_archived_account_is_not_available()
    {
        _account.Archive(Now);

        Assert.Equal([MovementError.AccountNotAvailable], (await Create(Valid)).Errors);
    }

    [Fact]
    public async Task A_category_of_the_other_type_is_not_available()
    {
        var result = await Create(Valid, MovementType.Income);

        Assert.Equal([MovementError.CategoryNotAvailable], result.Errors);
    }

    [Fact]
    public async Task All_the_errors_come_together()
    {
        var result = await Create(
            Valid with
            {
                Date = Today.AddDays(1),
                AccountId = Guid.NewGuid(),
                CategoryId = Guid.NewGuid(),
            }
        );

        Assert.Equal(
            [MovementError.FutureDate, MovementError.AccountNotAvailable, MovementError.CategoryNotAvailable],
            result.Errors
        );
    }

    [Fact]
    public async Task Update_changes_everything_but_the_type_and_the_registration()
    {
        var created = (await Create(Valid)).Movement!;

        var result = await UpdateMovement.ExecuteAsync(
            created.Id,
            Valid with
            {
                AmountCents = -900,
                Date = Today.AddDays(-3),
                Note = null,
            },
            default
        );

        Assert.Equal(created with { AmountCents = -900, Date = Today.AddDays(-3), Note = null }, result!.Movement);
        Assert.Equal(-900, Assert.Single(_movements.Items).AmountCents);
    }

    [Fact]
    public async Task Update_with_errors_does_not_change_the_movement()
    {
        var created = (await Create(Valid)).Movement!;

        var result = await UpdateMovement.ExecuteAsync(
            created.Id,
            Valid with
            {
                AmountCents = 1,
                Date = Today.AddDays(1),
                AccountId = Guid.NewGuid(),
            },
            default
        );

        Assert.Equal([MovementError.FutureDate, MovementError.AccountNotAvailable], result!.Errors);
        Assert.Null(result.Movement);
        Assert.Equal(2_550, Assert.Single(_movements.Items).AmountCents);
    }

    [Fact]
    public async Task Update_and_delete_tell_when_the_movement_does_not_exist()
    {
        var created = (await Create(Valid)).Movement!;

        Assert.Null(await UpdateMovement.ExecuteAsync(Guid.NewGuid(), Valid, default));
        Assert.True(await DeleteMovement.ExecuteAsync(created.Id, default));
        Assert.False(await DeleteMovement.ExecuteAsync(created.Id, default));
    }

    [Fact]
    public void The_month_is_that_of_Bolivia()
    {
        var stillNovember = new DateTimeOffset(2026, 12, 1, 3, 59, 0, TimeSpan.Zero);

        Assert.Equal(new DateOnly(2026, 11, 1), BoliviaCalendar.FirstDayOfMonth(stillNovember));
        Assert.Equal(new DateOnly(2026, 12, 1), BoliviaCalendar.FirstDayOfMonth(stillNovember.AddMinutes(1)));
    }

    private sealed class FakeSession : ITenantContext
    {
        public Guid TenantId { get; } = Guid.NewGuid();
        public Guid UserId { get; } = Guid.NewGuid();
    }

    private sealed class OneAccount(Account account) : IAccountRepository
    {
        public Task<Account?> FindAsync(Guid id, CancellationToken cancellationToken) =>
            Task.FromResult(id == account.Id ? account : null);

        public Task<IReadOnlyList<Account>> ListActiveAsync(CancellationToken cancellationToken) =>
            throw new NotSupportedException();

        public Task<bool> TryAddAsync(Account added, CancellationToken cancellationToken) =>
            throw new NotSupportedException();

        public Task<bool> TryUpdateAsync(Account updated, CancellationToken cancellationToken) =>
            throw new NotSupportedException();
    }

    private sealed class OneCategory(Category category) : ICategoryRepository
    {
        public Task<Category?> FindAsync(Guid id, CancellationToken cancellationToken) =>
            Task.FromResult(id == category.Id ? category : null);

        public Task<IReadOnlyList<Category>> ListAsync(MovementType? type, CancellationToken cancellationToken) =>
            throw new NotSupportedException();

        public Task<bool> TryAddAsync(Category added, CancellationToken cancellationToken) =>
            throw new NotSupportedException();

        public Task<bool> TryUpdateAsync(Category updated, CancellationToken cancellationToken) =>
            throw new NotSupportedException();

        public Task<bool> DeleteAsync(Guid id, CancellationToken cancellationToken) =>
            throw new NotSupportedException();
    }

    private sealed class FixedTime : TimeProvider
    {
        public override DateTimeOffset GetUtcNow() => Now;
    }
}
