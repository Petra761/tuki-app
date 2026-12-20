using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using Tuki.Tests.Support;

namespace Tuki.Tests.Finance;

/// <summary>Saldo total (TK-82). Cada test usa un tenant nuevo.</summary>
[Collection(PostgresCollection.Name)]
public sealed class TotalBalanceApiTests(PostgresFixture postgres) : IAsyncLifetime
{
    private const string Accounts = "/api/v1/accounts";
    private const string Balance = "/api/v1/summary/balance";

    private FinanceFactory _factory = null!;
    private HttpClient _client = null!;

    public Task InitializeAsync()
    {
        _factory = new FinanceFactory(postgres);
        _client = _factory.CreateClientFor(Guid.NewGuid());
        return Task.CompletedTask;
    }

    public async Task DisposeAsync() => await _factory.DisposeAsync();

    private async Task<Guid> Create(string name, string kind, long initialBalanceCents, bool includeInTotal = true)
    {
        var response = await _client.PostAsJsonAsync(
            Accounts,
            new
            {
                name,
                kind,
                initialBalanceCents,
                includeInTotal,
            }
        );
        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        var account = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal(includeInTotal, account.GetProperty("includeInTotal").GetBoolean());
        return account.GetProperty("id").GetGuid();
    }

    private static async Task<long> Total(HttpClient client) =>
        (await client.GetFromJsonAsync<JsonElement>(Balance)).GetProperty("totalBalanceCents").GetInt64();

    [Fact]
    public async Task A_new_tenant_has_zero()
    {
        Assert.Equal(0, await Total(_client));
    }

    [Fact]
    public async Task Adds_every_kind_of_account_including_debts()
    {
        await Create("Ahorros", "cash", 100_000);
        await Create("Crédito", "card", -30_050);
        await Create("Juan", "person", 5_000);

        Assert.Equal(74_950, await Total(_client));
    }

    [Fact]
    public async Task Accounts_out_of_the_total_do_not_count_but_are_still_listed_with_their_balance()
    {
        await Create("Ahorros", "cash", 100_000);
        var juan = await Create("Juan", "person", 5_000, includeInTotal: false);

        Assert.Equal(100_000, await Total(_client));
        var list = await _client.GetFromJsonAsync<JsonElement>(Accounts);
        var listed = Assert.Single(list.GetProperty("items").EnumerateArray(), a =>
            a.GetProperty("id").GetGuid() == juan
        );
        Assert.Equal(5_000, listed.GetProperty("balanceCents").GetInt64());
    }

    [Fact]
    public async Task The_person_can_take_an_account_out_of_the_total_and_put_it_back()
    {
        var id = await Create("Juan", "person", 5_000);

        foreach (var (includeInTotal, expected) in new[] { (false, 0L), (true, 5_000L) })
        {
            await _client.PutAsJsonAsync(
                $"{Accounts}/{id}",
                new
                {
                    name = "Juan",
                    kind = "person",
                    includeInTotal,
                }
            );
            Assert.Equal(expected, await Total(_client));
        }
    }

    [Fact]
    public async Task Archived_accounts_do_not_count()
    {
        var id = await Create("Ahorros", "cash", 100_000);

        await _client.PostAsync($"{Accounts}/{id}/archive", null);

        Assert.Equal(0, await Total(_client));
    }

    [Fact]
    public async Task Does_not_add_accounts_of_another_tenant()
    {
        await Create("Ahorros", "cash", 100_000);

        Assert.Equal(0, await Total(_factory.CreateClientFor(Guid.NewGuid())));
    }

    [Fact]
    public async Task Without_token_is_unauthorized_problem()
    {
        await ProblemAssert.Is(
            await _factory.CreateClient().GetAsync(Balance),
            HttpStatusCode.Unauthorized,
            "unauthorized"
        );
    }
}
