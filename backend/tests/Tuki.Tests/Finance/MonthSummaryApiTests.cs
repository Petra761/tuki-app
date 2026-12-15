using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using Tuki.Tests.Support;

namespace Tuki.Tests.Finance;

/// <summary>
/// Resumen del mes (TK-84). Usa febrero de 2026, un mes ya pasado y de 28 días. Cada test usa
/// un tenant nuevo.
/// </summary>
[Collection(PostgresCollection.Name)]
public sealed class MonthSummaryApiTests(PostgresFixture postgres) : IAsyncLifetime
{
    private const string Url = "/api/v1/summary/month";
    private const string February = Url + "?month=2026-02";

    private static readonly DateOnly MidFebruary = new(2026, 2, 14);

    private FinanceFactory _factory = null!;
    private HttpClient _client = null!;
    private Guid _account;
    private Guid _food;
    private Guid _pets;
    private Guid _sales;

    public async Task InitializeAsync()
    {
        _factory = new FinanceFactory(postgres);
        _client = _factory.CreateClientFor(Guid.NewGuid());
        _account = await CreateAccount("Ahorros");
        _food = await CreateCategory("Almuerzos", "expense");
        _pets = await CreateCategory("Mascotas", "expense");
        _sales = await CreateCategory("Ventas", "income");
    }

    public async Task DisposeAsync() => await _factory.DisposeAsync();

    private Task<Guid> CreateAccount(string name, bool includeInTotal = true) =>
        Post(
            "/api/v1/accounts",
            new
            {
                name,
                kind = "cash",
                initialBalanceCents = 999,
                includeInTotal,
            }
        );

    private Task<Guid> CreateCategory(string name, string type) =>
        Post(
            "/api/v1/categories",
            new
            {
                name,
                type,
                icon = "paw",
            }
        );

    private Task<Guid> Register(Guid categoryId, long amountCents, DateOnly? date = null, Guid? accountId = null) =>
        Post(
            "/api/v1/movements",
            new
            {
                type = categoryId == _sales ? "income" : "expense",
                amountCents,
                date = date ?? MidFebruary,
                accountId = accountId ?? _account,
                categoryId,
            }
        );

    private async Task<Guid> Post(string url, object body)
    {
        var response = await _client.PostAsJsonAsync(url, body);
        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        return (await response.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid();
    }

    private static async Task<JsonElement> Get(HttpClient client, string url)
    {
        var response = await client.GetAsync(url);
        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        return await response.Content.ReadFromJsonAsync<JsonElement>();
    }

    /// <summary>Ingresos, gastos y diferencia; después, ingresos y gastos del mes anterior.</summary>
    private static List<long> Totals(JsonElement summary) =>
        new[] { "incomeCents", "expenseCents", "netCents", "previousIncomeCents", "previousExpenseCents" }
            .Select(name => summary.GetProperty(name).GetInt64())
            .ToList();

    private static List<(string?, string?, long)> Categories(JsonElement summary) =>
        summary
            .GetProperty("byCategory")
            .EnumerateArray()
            .Select(c =>
                (
                    c.GetProperty("type").GetString(),
                    c.GetProperty("name").GetString(),
                    c.GetProperty("totalCents").GetInt64()
                )
            )
            .ToList();

    [Fact]
    public async Task A_month_without_movements_is_all_zero()
    {
        var summary = await Get(_client, February);

        Assert.Equal("2026-02", summary.GetProperty("month").GetString());
        Assert.Equal([0, 0, 0, 0, 0], Totals(summary));
        Assert.Empty(Categories(summary));
    }

    [Fact]
    public async Task Adds_the_movements_of_the_month_and_orders_the_categories()
    {
        await Register(_food, 3_000);
        await Register(_pets, 4_000);
        await Register(_pets, 1_500);
        await Register(_sales, 5_000);

        var summary = await Get(_client, February);

        Assert.Equal([5_000, 8_500, -3_500, 0, 0], Totals(summary));
        Assert.Equal(
            [("expense", "Mascotas", 5_500), ("expense", "Almuerzos", 3_000), ("income", "Ventas", 5_000)],
            Categories(summary)
        );
        var pets = summary.GetProperty("byCategory")[0];
        Assert.Equal(_pets, pets.GetProperty("categoryId").GetGuid());
        Assert.Equal("paw", pets.GetProperty("icon").GetString());
    }

    [Fact]
    public async Task Refunds_subtract_and_can_leave_a_category_below_zero()
    {
        await Register(_food, 3_000);
        await Register(_food, -1_000);
        await Register(_pets, -500);

        var summary = await Get(_client, February);

        Assert.Equal([0, 1_500, -1_500, 0, 0], Totals(summary));
        Assert.Equal([("expense", "Almuerzos", 2_000), ("expense", "Mascotas", -500)], Categories(summary));
    }

    [Fact]
    public async Task The_month_goes_from_its_first_to_its_last_day()
    {
        await Register(_food, 1, new DateOnly(2025, 12, 31));
        await Register(_food, 10, new DateOnly(2026, 1, 1));
        await Register(_sales, 20, new DateOnly(2026, 1, 31));
        await Register(_food, 100, new DateOnly(2026, 2, 1));
        await Register(_food, 200, new DateOnly(2026, 2, 28));
        await Register(_food, 1_000, new DateOnly(2026, 3, 1));

        Assert.Equal([0, 300, -300, 20, 10], Totals(await Get(_client, February)));
        Assert.Equal([20, 10, 10, 0, 1], Totals(await Get(_client, Url + "?month=2026-01")));
    }

    [Fact]
    public async Task Filters_by_account()
    {
        var other = await CreateAccount("Viaje");
        await Register(_food, 100);
        await Register(_food, 700, accountId: other);
        await Register(_food, 30, MidFebruary.AddMonths(-1), other);

        Assert.Equal([0, 800, -800, 0, 30], Totals(await Get(_client, February)));
        Assert.Equal([0, 700, -700, 0, 30], Totals(await Get(_client, $"{February}&accountId={other}")));
        Assert.Equal([0, 0, 0, 0, 0], Totals(await Get(_client, $"{February}&accountId={Guid.NewGuid()}")));
    }

    [Fact]
    public async Task Counts_accounts_out_of_the_total_balance_but_not_the_archived_ones()
    {
        var excluded = await CreateAccount("Juan", includeInTotal: false);
        var archived = await CreateAccount("Vieja");
        await Register(_food, 100, accountId: excluded);
        await Register(_food, 700, accountId: archived);
        await _client.PostAsync($"/api/v1/accounts/{archived}/archive", null);

        Assert.Equal([0, 100, -100, 0, 0], Totals(await Get(_client, February)));
        Assert.Equal([0, 700, -700, 0, 0], Totals(await Get(_client, $"{February}&accountId={archived}")));
    }

    [Theory]
    [InlineData("")]
    [InlineData("?month=")]
    [InlineData("?month=2026-13")]
    [InlineData("?month=2026-2")]
    [InlineData("?month=2026-02-01")]
    [InlineData("?month=0000-01")]
    [InlineData("?month=0001-01")]
    public async Task An_invalid_month_is_validation_problem(string query)
    {
        var problem = await ProblemAssert.Is(
            await _client.GetAsync(Url + query),
            HttpStatusCode.BadRequest,
            "validation_error"
        );

        var field = Assert.Single(problem.GetProperty("errors").EnumerateObject()).Name;
        Assert.Equal("month", field);
    }

    [Theory]
    [InlineData("1000-01")]
    [InlineData("9999-12")]
    public async Task The_first_and_last_valid_months_do_not_fail(string month)
    {
        Assert.Equal([0, 0, 0, 0, 0], Totals(await Get(_client, $"{Url}?month={month}")));
    }

    [Fact]
    public async Task Does_not_add_movements_of_another_tenant()
    {
        await Register(_food, 100);
        var other = _factory.CreateClientFor(Guid.NewGuid());

        Assert.Equal([0, 0, 0, 0, 0], Totals(await Get(other, February)));
        Assert.Equal([0, 0, 0, 0, 0], Totals(await Get(other, $"{February}&accountId={_account}")));
    }

    [Fact]
    public async Task Without_token_is_unauthorized_problem()
    {
        await ProblemAssert.Is(
            await _factory.CreateClient().GetAsync(February),
            HttpStatusCode.Unauthorized,
            "unauthorized"
        );
    }
}
