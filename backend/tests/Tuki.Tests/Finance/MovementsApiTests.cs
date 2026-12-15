using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using Tuki.Tests.Support;

namespace Tuki.Tests.Finance;

/// <summary>Registrar y ver movimientos (TK-76 a TK-78). Cada test usa un tenant nuevo.</summary>
[Collection(PostgresCollection.Name)]
public sealed class MovementsApiTests(PostgresFixture postgres) : IAsyncLifetime
{
    private const string Url = "/api/v1/movements";
    private const string Accounts = "/api/v1/accounts";
    private const string Categories = "/api/v1/categories";

    private static readonly DateOnly Today = DateOnly.FromDateTime(DateTime.UtcNow.AddHours(-4));

    private FinanceFactory _factory = null!;
    private HttpClient _client = null!;
    private Guid _account;
    private Guid _expense;
    private Guid _income;

    public async Task InitializeAsync()
    {
        _factory = new FinanceFactory(postgres);
        _client = _factory.CreateClientFor(Guid.NewGuid());
        _account = await CreateAccount("Ahorros", 100_000);
        _expense = await CreateCategory("Mascotas", "expense");
        _income = await CreateCategory("Ventas", "income");
    }

    public async Task DisposeAsync() => await _factory.DisposeAsync();

    private async Task<Guid> CreateAccount(string name, long initialBalanceCents, string kind = "cash") =>
        await CreatedId(await _client.PostAsJsonAsync(Accounts, new { name, kind, initialBalanceCents }));

    private async Task<Guid> CreateCategory(string name, string type) =>
        await CreatedId(await _client.PostAsJsonAsync(Categories, new { name, type, icon = "paw" }));

    private static async Task<Guid> CreatedId(HttpResponseMessage response)
    {
        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        return (await response.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid();
    }

    private Task<HttpResponseMessage> Post(
        string? type, long? amountCents, DateOnly? date = null, string? note = null, Guid? accountId = null,
        Guid? categoryId = null) =>
        _client.PostAsJsonAsync(Url, new
        {
            type,
            amountCents,
            date = date ?? Today,
            note,
            accountId = accountId ?? _account,
            categoryId = categoryId ?? (type == "income" ? _income : _expense),
        });

    private async Task Register(
        string type, long amountCents, DateOnly? date = null, string? note = null, Guid? accountId = null) =>
        await CreatedId(await Post(type, amountCents, date, note, accountId));

    private async Task<List<string?>> Notes(string query = "")
    {
        var body = await _client.GetFromJsonAsync<JsonElement>(Url + query);
        return body.GetProperty("items").EnumerateArray().Select(m => m.GetProperty("note").GetString()).ToList();
    }

    private static string Day(DateOnly date) => date.ToString("yyyy-MM-dd");

    [Fact]
    public async Task Create_returns_the_movement_and_lists_it_the_same()
    {
        var response = await Post("expense", 2_550, note: "  Alimento ");

        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        var created = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal("expense", created.GetProperty("type").GetString());
        Assert.Equal(2_550, created.GetProperty("amountCents").GetInt64());
        Assert.Equal(Day(Today), created.GetProperty("date").GetString());
        Assert.Equal("Alimento", created.GetProperty("note").GetString());
        Assert.Equal(_account, created.GetProperty("accountId").GetGuid());
        Assert.Equal("Ahorros", created.GetProperty("accountName").GetString());
        Assert.Equal(_expense, created.GetProperty("categoryId").GetGuid());
        Assert.Equal("Mascotas", created.GetProperty("categoryName").GetString());
        Assert.Equal("paw", created.GetProperty("categoryIcon").GetString());

        var list = await _client.GetFromJsonAsync<JsonElement>(Url);
        var listed = Assert.Single(list.GetProperty("items").EnumerateArray());
        Assert.Equal(created.GetProperty("id").GetGuid(), listed.GetProperty("id").GetGuid());
        Assert.Equal("Mascotas", listed.GetProperty("categoryName").GetString());
    }

    [Fact]
    public async Task An_empty_note_is_null()
    {
        await Register("expense", 100, note: "   ");

        Assert.Equal([null], await Notes());
    }

    [Theory]
    [InlineData(null, 100L, "type")]
    [InlineData("gasto", 100L, "type")]
    [InlineData("expense", null, "amountCents")]
    [InlineData("expense", 0L, "amountCents")]
    [InlineData("expense", 10_000_000_000L, "amountCents")]
    [InlineData("expense", -10_000_000_000L, "amountCents")]
    public async Task Invalid_type_or_amount_is_validation_problem_of_that_field(
        string? type, long? amountCents, string field)
    {
        var problem = await ProblemAssert.Is(
            await Post(type, amountCents), HttpStatusCode.BadRequest, "validation_error");

        Assert.Equal([field], problem.GetProperty("errors").EnumerateObject().Select(e => e.Name));
        Assert.Empty(await Notes());
    }

    [Fact]
    public async Task Date_account_and_category_are_validated_together()
    {
        var problem = await ProblemAssert.Is(
            await Post("expense", 100, Today.AddDays(1), accountId: Guid.NewGuid(), categoryId: _income),
            HttpStatusCode.BadRequest, "validation_error");

        Assert.Equal(
            ["accountId", "categoryId", "date"],
            problem.GetProperty("errors").EnumerateObject().Select(e => e.Name).Order());
        Assert.Empty(await Notes());
    }

    [Fact]
    public async Task Missing_fields_and_a_long_note_are_validation_problems()
    {
        var problem = await ProblemAssert.Is(
            await _client.PostAsJsonAsync(Url, new { note = new string('a', 101) }),
            HttpStatusCode.BadRequest, "validation_error");

        Assert.Equal(
            ["accountId", "amountCents", "categoryId", "date", "note", "type"],
            problem.GetProperty("errors").EnumerateObject().Select(e => e.Name).Order());
    }

    [Fact]
    public async Task List_goes_from_the_most_recent_day_and_registration()
    {
        await Register("expense", 100, Today, "hoy primero");
        await Register("expense", 100, Today.AddDays(-2), "antes de ayer");
        await Register("expense", 100, Today, "hoy después");

        Assert.Equal(["hoy después", "hoy primero", "antes de ayer"], await Notes());
        Assert.Equal(["hoy después"], await Notes("?limit=1"));
    }

    [Fact]
    public async Task List_filters_by_days_type_and_account()
    {
        var other = await CreateAccount("Viaje", 0);
        await Register("expense", 100, Today, "gasto de hoy");
        await Register("income", 100, Today.AddDays(-1), "ingreso de ayer");
        await Register("expense", 100, Today.AddDays(-2), "gasto de la otra", other);

        Assert.Equal(["ingreso de ayer"], await Notes($"?from={Day(Today.AddDays(-1))}&to={Day(Today.AddDays(-1))}"));
        Assert.Equal(["gasto de hoy", "ingreso de ayer"], await Notes($"?from={Day(Today.AddDays(-1))}"));
        Assert.Equal(["gasto de la otra"], await Notes($"?to={Day(Today.AddDays(-2))}"));
        Assert.Equal(["ingreso de ayer"], await Notes("?type=income"));
        Assert.Equal(["gasto de la otra"], await Notes($"?accountId={other}"));
        Assert.Empty(await Notes($"?accountId={Guid.NewGuid()}"));
    }

    [Theory]
    [InlineData("?type=otro", "type")]
    [InlineData("?limit=0", "limit")]
    [InlineData("?limit=501", "limit")]
    [InlineData("?from=ayer", "from")]
    [InlineData("?from=2026-12-02&to=2026-12-01", "to")]
    public async Task Invalid_filters_are_validation_problems(string query, string field)
    {
        var problem = await ProblemAssert.Is(
            await _client.GetAsync(Url + query), HttpStatusCode.BadRequest, "validation_error");

        var name = Assert.Single(problem.GetProperty("errors").EnumerateObject()).Name;
        Assert.Equal(field, name, ignoreCase: true);
    }

    [Fact]
    public async Task Movements_of_an_archived_account_come_only_when_asking_for_it()
    {
        await Register("expense", 100, note: "archivado");
        await _client.PostAsync($"{Accounts}/{_account}/archive", null);

        Assert.Empty(await Notes());
        Assert.Equal(["archivado"], await Notes($"?accountId={_account}"));
        var problem = await ProblemAssert.Is(
            await Post("expense", 100), HttpStatusCode.BadRequest, "validation_error");
        Assert.True(problem.GetProperty("errors").TryGetProperty("accountId", out _));
    }

    [Fact]
    public async Task Without_token_is_unauthorized_problem()
    {
        await ProblemAssert.Is(await _factory.CreateClient().GetAsync(Url), HttpStatusCode.Unauthorized, "unauthorized");
    }
}
