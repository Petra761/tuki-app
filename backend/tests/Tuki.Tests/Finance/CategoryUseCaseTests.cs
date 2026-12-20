extern alias finance;

using finance::Tuki.Finance.Application;
using finance::Tuki.Finance.Domain;

namespace Tuki.Tests.Finance;

public sealed class CategoryUseCaseTests
{
    private static readonly DateTimeOffset Now = new(2026, 12, 15, 10, 0, 0, TimeSpan.Zero);

    private readonly FakeSession _session = new();
    private readonly FakeSeeder _seeder = new();
    private readonly FakeCategories _categories = new();
    private readonly FakeMovements _movements = new();

    private ListCategoriesUseCase ListCategories => new(_seeder, _categories, _movements, new FixedTime());
    private CreateCategoryUseCase CreateCategory => new(_session, _seeder, _categories, new FixedTime());
    private UpdateCategoryUseCase UpdateCategory => new(_categories, _movements, new FixedTime());
    private DeleteCategoryUseCase DeleteCategory => new(_categories, _movements);

    private async Task<CategoryDetails> Created(string name, MovementType type = MovementType.Expense) =>
        (await CreateCategory.ExecuteAsync(name, type, "paw", default))!;

    [Fact]
    public async Task Create_saves_the_category_in_the_tenant_of_the_session()
    {
        var created = await Created(" Mascotas ");

        var saved = Assert.Single(_categories.Items);
        Assert.Equal(_session.TenantId, saved.TenantId);
        Assert.Equal(Now, saved.CreatedAt);
        Assert.Equal(new CategoryDetails(saved.Id, "Mascotas", MovementType.Expense, "paw", 0), created);
        Assert.True(_seeder.WasCalled);
    }

    [Fact]
    public async Task Create_with_a_repeated_name_returns_nothing()
    {
        await Created("Mascotas");

        Assert.Null(await CreateCategory.ExecuteAsync("mascotas", MovementType.Expense, "paw", default));
    }

    [Fact]
    public async Task List_seeds_the_tenant_filters_by_type_and_orders_by_name()
    {
        await Created("Viajes");
        await Created("mascotas");
        await Created("Ventas", MovementType.Income);
        _seeder.WasCalled = false;

        var all = await ListCategories.ExecuteAsync(null, default);
        var incomes = await ListCategories.ExecuteAsync(MovementType.Income, default);

        Assert.Equal(["mascotas", "Ventas", "Viajes"], all.Select(c => c.Name));
        Assert.Equal(["Ventas"], incomes.Select(c => c.Name));
        Assert.True(_seeder.WasCalled);
    }

    [Fact]
    public async Task Update_changes_only_name_and_icon()
    {
        var created = await Created("Mascotas");

        var result = await UpdateCategory.ExecuteAsync(created.Id, "Gatos", "cat", default);

        Assert.Equal(UpdateStatus.Updated, result.Status);
        Assert.Equal(created with { Name = "Gatos", Icon = "cat" }, result.Value);
    }

    [Fact]
    public async Task Update_tells_apart_a_missing_category_from_a_repeated_name()
    {
        await Created("Mascotas");
        var other = await Created("Viajes");

        var missing = await UpdateCategory.ExecuteAsync(Guid.NewGuid(), "Otra", "paw", default);
        var repeated = await UpdateCategory.ExecuteAsync(other.Id, "mascotas", "paw", default);

        Assert.Equal(new UpdateResult<CategoryDetails>(UpdateStatus.NotFound), missing);
        Assert.Equal(new UpdateResult<CategoryDetails>(UpdateStatus.DuplicateName), repeated);
    }

    [Fact]
    public async Task Delete_tells_whether_the_category_existed()
    {
        var created = await Created("Mascotas");

        Assert.Equal(DeleteCategoryStatus.Deleted, (await DeleteCategory.ExecuteAsync(created.Id, default)).Status);
        Assert.Equal(DeleteCategoryStatus.NotFound, (await DeleteCategory.ExecuteAsync(created.Id, default)).Status);
    }

    [Fact]
    public async Task Delete_keeps_a_category_with_movements_and_says_how_many()
    {
        var created = await Created("Mascotas");
        _movements.Items.Add(new Movement { CategoryId = created.Id, AmountCents = 100 });

        var result = await DeleteCategory.ExecuteAsync(created.Id, default);

        Assert.Equal(new DeleteCategoryResult(DeleteCategoryStatus.InUse, 1), result);
        Assert.Single(_categories.Items);
    }

    [Theory]
    [InlineData(MovementType.Expense, "expense")]
    [InlineData(MovementType.Income, "income")]
    public void Type_codes_are_those_of_the_contract(MovementType type, string code)
    {
        Assert.Equal(code, type.ToCode());
        Assert.Equal(type, MovementTypeCodes.FromCode(code));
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

    private sealed class FakeCategories : ICategoryRepository
    {
        public List<Category> Items { get; } = [];

        public Task<IReadOnlyList<Category>> ListAsync(MovementType? type, CancellationToken cancellationToken) =>
            Task.FromResult<IReadOnlyList<Category>>(Items.Where(c => type is null || c.Type == type).ToList());

        public Task<Category?> FindAsync(Guid id, CancellationToken cancellationToken) =>
            Task.FromResult(Items.SingleOrDefault(c => c.Id == id));

        public Task<bool> TryAddAsync(Category category, CancellationToken cancellationToken)
        {
            if (IsRepeated(category))
            {
                return Task.FromResult(false);
            }

            Items.Add(category);
            return Task.FromResult(true);
        }

        public Task<bool> TryUpdateAsync(Category category, CancellationToken cancellationToken) =>
            Task.FromResult(!IsRepeated(category));

        public Task<bool> DeleteAsync(Guid id, CancellationToken cancellationToken) =>
            Task.FromResult(Items.RemoveAll(c => c.Id == id) == 1);

        private bool IsRepeated(Category category) =>
            Items.Any(c =>
                c.Id != category.Id && c.Type == category.Type && c.NormalizedName == category.NormalizedName
            );
    }

    private sealed class FixedTime : TimeProvider
    {
        public override DateTimeOffset GetUtcNow() => Now;
    }
}
