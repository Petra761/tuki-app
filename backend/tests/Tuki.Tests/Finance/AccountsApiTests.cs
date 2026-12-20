using System.Net;
using System.Net.Http.Json;
using System.Text;
using System.Text.Json;
using Tuki.Tests.Support;

namespace Tuki.Tests.Finance;

/// <summary>Cada test usa un tenant nuevo, así que no dependen unos de otros.</summary>
[Collection(PostgresCollection.Name)]
public sealed class AccountsApiTests(PostgresFixture postgres) : IAsyncLifetime
{
    private const string Url = "/api/v1/accounts";

    private readonly Guid _tenantId = Guid.NewGuid();
    private FinanceFactory _factory = null!;
    private HttpClient _client = null!;

    public Task InitializeAsync()
    {
        _factory = new FinanceFactory(postgres);
        _client = _factory.CreateClientFor(_tenantId);
        return Task.CompletedTask;
    }

    public async Task DisposeAsync() => await _factory.DisposeAsync();

    private static Task<HttpResponseMessage> Create(
        HttpClient client,
        string? name,
        string? kind = "cash",
        long? initialBalanceCents = 0
    ) =>
        client.PostAsJsonAsync(
            Url,
            new
            {
                name,
                kind,
                initialBalanceCents,
            }
        );

    private static async Task<Guid> CreateAndGetId(
        HttpClient client,
        string name,
        string kind = "cash",
        long initialBalanceCents = 0
    )
    {
        var response = await Create(client, name, kind, initialBalanceCents);
        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        return (await response.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid();
    }

    private static Task<HttpResponseMessage> Update(HttpClient client, Guid id, string name, string kind) =>
        client.PutAsJsonAsync(
            $"{Url}/{id}",
            new
            {
                name,
                kind,
                includeInTotal = true,
            }
        );

    private static Task<HttpResponseMessage> Archive(HttpClient client, Guid id) =>
        client.PostAsync($"{Url}/{id}/archive", null);

    private static async Task<List<JsonElement>> List(HttpClient client)
    {
        var response = await client.GetAsync(Url);
        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var body = await response.Content.ReadFromJsonAsync<JsonElement>();
        return body.GetProperty("items").EnumerateArray().ToList();
    }

    private static List<string?> Names(IEnumerable<JsonElement> accounts) =>
        accounts.Select(account => account.GetProperty("name").GetString()).ToList();

    [Fact]
    public async Task A_new_tenant_starts_with_the_seed_accounts_in_zero()
    {
        var accounts = await List(_client);

        Assert.Equal(["Efectivo", "Tarjeta", "Billetera digital"], Names(accounts));
        Assert.Equal(["cash", "card", "digital_wallet"], accounts.Select(a => a.GetProperty("kind").GetString()));
        Assert.All(accounts, a => Assert.Equal(0, a.GetProperty("balanceCents").GetInt64()));
    }

    [Fact]
    public async Task Simultaneous_first_requests_create_the_seed_accounts_once()
    {
        var lists = await Task.WhenAll(Enumerable.Range(0, 8).Select(_ => List(_client)));

        Assert.All(lists, accounts => Assert.Equal(3, accounts.Count));
    }

    [Theory]
    [InlineData(150_050)]
    [InlineData(0)]
    [InlineData(-9_999_999_999)]
    [InlineData(9_999_999_999)]
    public async Task Create_returns_the_account_with_its_initial_balance_as_current_balance(long cents)
    {
        var response = await Create(_client, "  Ahorros  ", "card", cents);

        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        var account = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal("Ahorros", account.GetProperty("name").GetString());
        Assert.Equal("card", account.GetProperty("kind").GetString());
        Assert.Equal(cents, account.GetProperty("initialBalanceCents").GetInt64());
        Assert.Equal(cents, account.GetProperty("balanceCents").GetInt64());
        Assert.True(account.GetProperty("includeInTotal").GetBoolean());
        Assert.False(account.GetProperty("archived").GetBoolean());
        Assert.True(account.TryGetProperty("createdAt", out _));
        Assert.False(account.TryGetProperty("tenantId", out _));

        var listed = Assert.Single(await List(_client), a =>
            a.GetProperty("id").GetGuid() == account.GetProperty("id").GetGuid()
        );
        Assert.Equal(cents, listed.GetProperty("balanceCents").GetInt64());
    }

    [Fact]
    public async Task List_is_ordered_by_kind_and_name()
    {
        await Create(_client, "Mamá", "person");
        await Create(_client, "banco", "card");
        await Create(_client, "Alcancía", "cash");

        Assert.Equal(
            ["Alcancía", "Efectivo", "banco", "Tarjeta", "Billetera digital", "Mamá"],
            Names(await List(_client))
        );
    }

    [Theory]
    [InlineData(null, "cash", 0L, "name")]
    [InlineData("   ", "cash", 0L, "name")]
    [InlineData("Cuenta", null, 0L, "kind")]
    [InlineData("Cuenta", "savings", 0L, "kind")]
    [InlineData("Cuenta", "cash", null, "initialBalanceCents")]
    [InlineData("Cuenta", "cash", 10_000_000_000, "initialBalanceCents")]
    [InlineData("Cuenta", "cash", -10_000_000_000, "initialBalanceCents")]
    public async Task Invalid_data_is_validation_problem_of_that_field(
        string? name,
        string? kind,
        long? cents,
        string field
    )
    {
        var response = await Create(_client, name, kind, cents);

        var problem = await ProblemAssert.Is(response, HttpStatusCode.BadRequest, "validation_error");
        Assert.Equal([field], problem.GetProperty("errors").EnumerateObject().Select(e => e.Name));
    }

    [Fact]
    public async Task Name_has_up_to_50_characters_without_counting_outer_spaces()
    {
        var longest = new string('a', 50);

        Assert.Equal(HttpStatusCode.Created, (await Create(_client, $" {longest} ")).StatusCode);
        await ProblemAssert.Is(await Create(_client, longest + "a"), HttpStatusCode.BadRequest, "validation_error");
    }

    [Fact]
    public async Task Balance_with_decimals_is_rejected_instead_of_rounded()
    {
        var json = """{"name":"Cuenta","kind":"cash","initialBalanceCents":12.5}""";

        var response = await _client.PostAsync(Url, new StringContent(json, Encoding.UTF8, "application/json"));

        await ProblemAssert.Is(response, HttpStatusCode.BadRequest, "validation_error");
        Assert.DoesNotContain("Cuenta", Names(await List(_client)));
    }

    [Theory]
    [InlineData("Ahorros")]
    [InlineData(" AHORROS ")]
    public async Task Repeated_name_is_duplicate_name_problem(string repeated)
    {
        await Create(_client, "Ahorros");

        var response = await Create(_client, repeated, "card");

        await ProblemAssert.Is(response, HttpStatusCode.Conflict, "duplicate_name");
    }

    [Fact]
    public async Task First_account_cannot_take_the_name_of_a_seed_account()
    {
        var response = await Create(_client, "Efectivo");

        await ProblemAssert.Is(response, HttpStatusCode.Conflict, "duplicate_name");
        Assert.Equal(3, (await List(_client)).Count);
    }

    [Fact]
    public async Task Get_returns_the_account()
    {
        var id = await CreateAndGetId(_client, "Ahorros", "card", -2_500);

        var response = await _client.GetAsync($"{Url}/{id}");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var account = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal(id, account.GetProperty("id").GetGuid());
        Assert.Equal("Ahorros", account.GetProperty("name").GetString());
        Assert.Equal("card", account.GetProperty("kind").GetString());
        Assert.Equal(-2_500, account.GetProperty("balanceCents").GetInt64());
    }

    [Fact]
    public async Task Update_changes_name_and_kind_but_not_the_initial_balance()
    {
        var id = await CreateAndGetId(_client, "Ahorros", "cash", 1_000);

        var response = await _client.PutAsJsonAsync(
            $"{Url}/{id}",
            new
            {
                name = "  Viaje ",
                kind = "digital_wallet",
                includeInTotal = false,
                initialBalanceCents = 999,
            }
        );

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var updated = await response.Content.ReadFromJsonAsync<JsonElement>();
        var listed = Assert.Single(await List(_client), a => a.GetProperty("id").GetGuid() == id);
        Assert.All([updated, listed], account =>
        {
            Assert.Equal("Viaje", account.GetProperty("name").GetString());
            Assert.Equal("digital_wallet", account.GetProperty("kind").GetString());
            Assert.False(account.GetProperty("includeInTotal").GetBoolean());
            Assert.Equal(1_000, account.GetProperty("initialBalanceCents").GetInt64());
        });
    }

    [Fact]
    public async Task Update_can_keep_its_name_or_change_only_its_case()
    {
        var id = await CreateAndGetId(_client, "Ahorros");

        Assert.Equal(HttpStatusCode.OK, (await Update(_client, id, "Ahorros", "card")).StatusCode);
        Assert.Equal(HttpStatusCode.OK, (await Update(_client, id, "AHORROS", "card")).StatusCode);
        Assert.Contains("AHORROS", Names(await List(_client)));
    }

    [Fact]
    public async Task Update_with_the_name_of_another_account_is_duplicate_name_problem()
    {
        var id = await CreateAndGetId(_client, "Ahorros");

        await ProblemAssert.Is(
            await Update(_client, id, "efectivo", "cash"),
            HttpStatusCode.Conflict,
            "duplicate_name"
        );
        Assert.Contains("Ahorros", Names(await List(_client)));
    }

    [Theory]
    [InlineData(" ", "cash", "name")]
    [InlineData("Cuenta", "savings", "kind")]
    public async Task Update_validates_like_create(string name, string kind, string field)
    {
        var id = await CreateAndGetId(_client, "Ahorros");

        var problem = await ProblemAssert.Is(
            await Update(_client, id, name, kind),
            HttpStatusCode.BadRequest,
            "validation_error"
        );

        Assert.Equal([field], problem.GetProperty("errors").EnumerateObject().Select(e => e.Name));
    }

    [Fact]
    public async Task Update_without_include_in_total_is_validation_problem_and_does_not_change_it()
    {
        var id = await CreateAndGetId(_client, "Ahorros");

        var problem = await ProblemAssert.Is(
            await _client.PutAsJsonAsync($"{Url}/{id}", new { name = "Viaje", kind = "cash" }),
            HttpStatusCode.BadRequest,
            "validation_error"
        );

        Assert.Equal(["includeInTotal"], problem.GetProperty("errors").EnumerateObject().Select(e => e.Name));
        Assert.Contains("Ahorros", Names(await List(_client)));
    }

    [Fact]
    public async Task Archived_account_is_not_listed_but_is_kept_and_frees_its_name()
    {
        var id = await CreateAndGetId(_client, "Ahorros");

        Assert.Equal(HttpStatusCode.NoContent, (await Archive(_client, id)).StatusCode);

        Assert.DoesNotContain("Ahorros", Names(await List(_client)));
        var archived = await _client.GetFromJsonAsync<JsonElement>($"{Url}/{id}");
        Assert.True(archived.GetProperty("archived").GetBoolean());
        Assert.Equal(HttpStatusCode.Created, (await Create(_client, "Ahorros")).StatusCode);
    }

    [Fact]
    public async Task Archiving_twice_is_not_an_error()
    {
        var id = await CreateAndGetId(_client, "Ahorros");

        Assert.Equal(HttpStatusCode.NoContent, (await Archive(_client, id)).StatusCode);
        Assert.Equal(HttpStatusCode.NoContent, (await Archive(_client, id)).StatusCode);
    }

    [Fact]
    public async Task Archived_seed_accounts_do_not_come_back()
    {
        foreach (var account in await List(_client))
        {
            await Archive(_client, account.GetProperty("id").GetGuid());
        }

        Assert.Empty(await List(_client));
    }

    [Theory]
    [InlineData("0190a0a0-0000-7000-8000-000000000000")]
    [InlineData("no-es-un-id")]
    public async Task Unknown_account_is_not_found_problem(string id)
    {
        var body = new
        {
            name = "Cuenta",
            kind = "cash",
            includeInTotal = true,
        };

        await ProblemAssert.Is(await _client.GetAsync($"{Url}/{id}"), HttpStatusCode.NotFound, "not_found");
        await ProblemAssert.Is(await _client.PutAsJsonAsync($"{Url}/{id}", body), HttpStatusCode.NotFound, "not_found");
        await ProblemAssert.Is(
            await _client.PostAsync($"{Url}/{id}/archive", null),
            HttpStatusCode.NotFound,
            "not_found"
        );
    }

    [Fact]
    public async Task Without_token_is_unauthorized_problem()
    {
        var anonymous = _factory.CreateClient();

        await ProblemAssert.Is(await anonymous.GetAsync(Url), HttpStatusCode.Unauthorized, "unauthorized");
        await ProblemAssert.Is(await Create(anonymous, "Cuenta"), HttpStatusCode.Unauthorized, "unauthorized");
    }
}
