using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using Tuki.Tests.Support;

namespace Tuki.Tests.Finance;

/// <summary>Registrar, ver, editar y eliminar movimientos (TK-76 a TK-81). Cada test usa un tenant nuevo.</summary>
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
        await CreatedId(
            await _client.PostAsJsonAsync(
                Accounts,
                new
                {
                    name,
                    kind,
                    initialBalanceCents,
                }
            )
        );

    private async Task<Guid> CreateCategory(string name, string type) =>
        await CreatedId(
            await _client.PostAsJsonAsync(
                Categories,
                new
                {
                    name,
                    type,
                    icon = "paw",
                }
            )
        );

    private static async Task<Guid> CreatedId(HttpResponseMessage response)
    {
        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        return (await response.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid();
    }

    private Task<HttpResponseMessage> Post(
        string? type,
        long? amountCents,
        DateOnly? date = null,
        string? note = null,
        Guid? accountId = null,
        Guid? categoryId = null
    ) =>
        _client.PostAsJsonAsync(
            Url,
            new
            {
                type,
                amountCents,
                date = date ?? Today,
                note,
                accountId = accountId ?? _account,
                categoryId = categoryId ?? (type == "income" ? _income : _expense),
            }
        );

    private Task<HttpResponseMessage> Put(
        Guid id,
        long? amountCents,
        DateOnly? date = null,
        string? note = null,
        Guid? accountId = null,
        Guid? categoryId = null
    ) =>
        _client.PutAsJsonAsync(
            $"{Url}/{id}",
            new
            {
                type = "income", // No se edita: se ignora.
                amountCents,
                date = date ?? Today,
                note,
                accountId = accountId ?? _account,
                categoryId = categoryId ?? _expense,
            }
        );

    private async Task<Guid> Register(
        string type,
        long amountCents,
        DateOnly? date = null,
        string? note = null,
        Guid? accountId = null
    ) => await CreatedId(await Post(type, amountCents, date, note, accountId));

    private async Task<List<string?>> Notes(string query = "")
    {
        var body = await _client.GetFromJsonAsync<JsonElement>(Url + query);
        return body.GetProperty("items").EnumerateArray().Select(m => m.GetProperty("note").GetString()).ToList();
    }

    private async Task<long> BalanceOf(Guid accountId) =>
        (await _client.GetFromJsonAsync<JsonElement>($"{Accounts}/{accountId}")).GetProperty("balanceCents").GetInt64();

    private async Task<int> MonthCountOf(Guid categoryId)
    {
        var body = await _client.GetFromJsonAsync<JsonElement>(Categories);
        return body.GetProperty("items")
            .EnumerateArray()
            .Single(c => c.GetProperty("id").GetGuid() == categoryId)
            .GetProperty("monthMovementCount")
            .GetInt32();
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

    [Fact]
    public async Task Balances_follow_the_movements()
    {
        await Register("expense", 30_000);
        Assert.Equal(70_000, await BalanceOf(_account));

        await Register("income", 5_000);
        Assert.Equal(75_000, await BalanceOf(_account));

        // Reembolso de un gasto y devolución de un ingreso: invierten el efecto.
        await Register("expense", -1_000);
        Assert.Equal(76_000, await BalanceOf(_account));
        await Register("income", -2_000);
        Assert.Equal(74_000, await BalanceOf(_account));

        var total = await _client.GetFromJsonAsync<JsonElement>("/api/v1/summary/balance");
        Assert.Equal(74_000, total.GetProperty("totalBalanceCents").GetInt64());
        var list = await _client.GetFromJsonAsync<JsonElement>(Accounts);
        Assert.Equal(
            [74_000L, 0L, 0L, 0L],
            list.GetProperty("items")
                .EnumerateArray()
                .Select(a => a.GetProperty("balanceCents").GetInt64())
                .OrderDescending()
        );
    }

    [Fact]
    public async Task Editing_an_account_returns_its_current_balance()
    {
        await Register("expense", 30_000);

        var response = await _client.PutAsJsonAsync(
            $"{Accounts}/{_account}",
            new
            {
                name = "Viaje",
                kind = "card",
                includeInTotal = true,
            }
        );

        var account = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal(70_000, account.GetProperty("balanceCents").GetInt64());
        Assert.Equal(100_000, account.GetProperty("initialBalanceCents").GetInt64());
    }

    [Fact]
    public async Task A_person_account_accepts_movements()
    {
        var juan = await CreateAccount("Juan", 0, "person");

        await Register("expense", 5_000, accountId: juan);

        Assert.Equal(-5_000, await BalanceOf(juan));
    }

    [Theory]
    [InlineData(null, 100L, "type")]
    [InlineData("gasto", 100L, "type")]
    [InlineData("expense", null, "amountCents")]
    [InlineData("expense", 0L, "amountCents")]
    [InlineData("expense", 10_000_000_000L, "amountCents")]
    [InlineData("expense", -10_000_000_000L, "amountCents")]
    public async Task Invalid_type_or_amount_is_validation_problem_of_that_field(
        string? type,
        long? amountCents,
        string field
    )
    {
        var problem = await ProblemAssert.Is(
            await Post(type, amountCents),
            HttpStatusCode.BadRequest,
            "validation_error"
        );

        Assert.Equal([field], problem.GetProperty("errors").EnumerateObject().Select(e => e.Name));
        Assert.Empty(await Notes());
    }

    [Fact]
    public async Task Date_account_and_category_are_validated_together()
    {
        var problem = await ProblemAssert.Is(
            await Post("expense", 100, Today.AddDays(1), accountId: Guid.NewGuid(), categoryId: _income),
            HttpStatusCode.BadRequest,
            "validation_error"
        );

        Assert.Equal(
            ["accountId", "categoryId", "date"],
            problem.GetProperty("errors").EnumerateObject().Select(e => e.Name).Order()
        );
        Assert.Empty(await Notes());
    }

    [Fact]
    public async Task Missing_fields_and_a_long_note_are_validation_problems()
    {
        var problem = await ProblemAssert.Is(
            await _client.PostAsJsonAsync(Url, new { note = new string('a', 101) }),
            HttpStatusCode.BadRequest,
            "validation_error"
        );

        Assert.Equal(
            ["accountId", "amountCents", "categoryId", "date", "note", "type"],
            problem.GetProperty("errors").EnumerateObject().Select(e => e.Name).Order()
        );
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
    [InlineData("?accountId=otra", "accountId")]
    [InlineData("?from=2026-12-02&to=2026-12-01", "to")]
    public async Task Invalid_filters_are_validation_problems(string query, string field)
    {
        var problem = await ProblemAssert.Is(
            await _client.GetAsync(Url + query),
            HttpStatusCode.BadRequest,
            "validation_error"
        );

        var name = Assert.Single(problem.GetProperty("errors").EnumerateObject()).Name;
        Assert.Equal(field, name);
    }

    [Fact]
    public async Task Movements_of_an_archived_account_come_only_when_asking_for_it()
    {
        await Register("expense", 100, note: "archivado");
        await _client.PostAsync($"{Accounts}/{_account}/archive", null);

        Assert.Empty(await Notes());
        Assert.Equal(["archivado"], await Notes($"?accountId={_account}"));
        Assert.Equal(0, await MonthCountOf(_expense));
        var problem = await ProblemAssert.Is(await Post("expense", 100), HttpStatusCode.BadRequest, "validation_error");
        Assert.True(problem.GetProperty("errors").TryGetProperty("accountId", out _));
    }

    [Fact]
    public async Task Categories_count_only_the_movements_of_this_month()
    {
        await Register("expense", 100);
        await Register("expense", 100, new DateOnly(Today.Year, Today.Month, 1).AddDays(-1));

        Assert.Equal(1, await MonthCountOf(_expense));
        Assert.Equal(0, await MonthCountOf(_income));

        var updated = await _client.PutAsJsonAsync($"{Categories}/{_expense}", new { name = "Gatos", icon = "cat" });
        var body = await updated.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal(1, body.GetProperty("monthMovementCount").GetInt32());
    }

    [Fact]
    public async Task A_category_with_movements_is_not_deleted_even_if_its_account_is_archived()
    {
        await Register("expense", 100);
        await Register("expense", 200);
        await _client.PostAsync($"{Accounts}/{_account}/archive", null);

        var problem = await ProblemAssert.Is(
            await _client.DeleteAsync($"{Categories}/{_expense}"),
            HttpStatusCode.Conflict,
            "category_in_use"
        );

        Assert.Equal(2, problem.GetProperty("movementCount").GetInt32());
        Assert.Equal(0, await MonthCountOf(_expense));
        Assert.Equal(HttpStatusCode.NoContent, (await _client.DeleteAsync($"{Categories}/{_income}")).StatusCode);
    }

    [Fact]
    public async Task Get_returns_the_movement_even_if_its_account_is_archived()
    {
        var id = await Register("expense", 2_550, note: "Alimento");
        await _client.PostAsync($"{Accounts}/{_account}/archive", null);

        var movement = await _client.GetFromJsonAsync<JsonElement>($"{Url}/{id}");

        Assert.Equal(id, movement.GetProperty("id").GetGuid());
        Assert.Equal("expense", movement.GetProperty("type").GetString());
        Assert.Equal(2_550, movement.GetProperty("amountCents").GetInt64());
        Assert.Equal("Alimento", movement.GetProperty("note").GetString());
        Assert.Equal("Ahorros", movement.GetProperty("accountName").GetString());
        Assert.Equal("Mascotas", movement.GetProperty("categoryName").GetString());
    }

    [Fact]
    public async Task Update_changes_the_movement_but_not_its_type()
    {
        var id = await Register("expense", 2_550, note: "Alimento");
        var other = await CreateCategory("Viajes", "expense");
        var yesterday = Today.AddDays(-1);

        var response = await Put(id, 4_000, yesterday, " Pasaje ", categoryId: other);

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var updated = await response.Content.ReadFromJsonAsync<JsonElement>();
        var saved = await _client.GetFromJsonAsync<JsonElement>($"{Url}/{id}");
        Assert.All([updated, saved], movement =>
        {
            Assert.Equal(id, movement.GetProperty("id").GetGuid());
            Assert.Equal("expense", movement.GetProperty("type").GetString());
            Assert.Equal(4_000, movement.GetProperty("amountCents").GetInt64());
            Assert.Equal(Day(yesterday), movement.GetProperty("date").GetString());
            Assert.Equal("Pasaje", movement.GetProperty("note").GetString());
            Assert.Equal("Viajes", movement.GetProperty("categoryName").GetString());
        });
    }

    [Fact]
    public async Task Changing_the_amount_or_the_account_fixes_both_balances()
    {
        var other = await CreateAccount("Viaje", 50_000);
        var id = await Register("expense", 30_000);

        await Put(id, 10_000);
        Assert.Equal((90_000, 50_000), (await BalanceOf(_account), await BalanceOf(other)));

        await Put(id, 20_000, accountId: other);
        Assert.Equal((100_000, 30_000), (await BalanceOf(_account), await BalanceOf(other)));
    }

    [Fact]
    public async Task Update_validates_like_create_and_changes_nothing()
    {
        var id = await Register("expense", 100, note: "original");

        var zero = await ProblemAssert.Is(await Put(id, 0), HttpStatusCode.BadRequest, "validation_error");
        Assert.Equal(["amountCents"], zero.GetProperty("errors").EnumerateObject().Select(e => e.Name));

        var together = await ProblemAssert.Is(
            await Put(id, 100, Today.AddDays(1), accountId: Guid.NewGuid(), categoryId: _income),
            HttpStatusCode.BadRequest,
            "validation_error"
        );
        Assert.Equal(
            ["accountId", "categoryId", "date"],
            together.GetProperty("errors").EnumerateObject().Select(e => e.Name).Order()
        );

        Assert.Equal(["original"], await Notes());
        Assert.Equal(99_900, await BalanceOf(_account));
    }

    [Fact]
    public async Task Deleted_movement_is_gone_and_the_balance_comes_back()
    {
        var id = await Register("expense", 30_000);

        Assert.Equal(HttpStatusCode.NoContent, (await _client.DeleteAsync($"{Url}/{id}")).StatusCode);

        Assert.Empty(await Notes());
        Assert.Equal(100_000, await BalanceOf(_account));
        await ProblemAssert.Is(await _client.GetAsync($"{Url}/{id}"), HttpStatusCode.NotFound, "not_found");
        await ProblemAssert.Is(await _client.DeleteAsync($"{Url}/{id}"), HttpStatusCode.NotFound, "not_found");
        await ProblemAssert.Is(await Put(id, 100), HttpStatusCode.NotFound, "not_found");
        Assert.Equal(HttpStatusCode.NoContent, (await _client.DeleteAsync($"{Categories}/{_expense}")).StatusCode);
    }

    [Fact]
    public async Task Without_token_is_unauthorized_problem()
    {
        await ProblemAssert.Is(
            await _factory.CreateClient().GetAsync(Url),
            HttpStatusCode.Unauthorized,
            "unauthorized"
        );
    }
}
