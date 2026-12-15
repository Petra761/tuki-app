extern alias finance;

using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using Microsoft.EntityFrameworkCore;
using Tuki.Tests.Support;
using ITenantOwned = finance::Tuki.Finance.Domain.ITenantOwned;

namespace Tuki.Tests.Finance;

/// <summary>Aislamiento entre tenants (TK-32): ninguno ve ni afecta los datos del otro.</summary>
[Collection(PostgresCollection.Name)]
public sealed class TenantIsolationTests(PostgresFixture postgres) : IAsyncLifetime
{
    private const string Url = "/api/v1/accounts";

    private readonly Guid _tenantA = Guid.NewGuid();
    private readonly Guid _tenantB = Guid.NewGuid();
    private FinanceFactory _factory = null!;
    private HttpClient _clientA = null!;
    private HttpClient _clientB = null!;

    public Task InitializeAsync()
    {
        _factory = new FinanceFactory(postgres);
        _clientA = _factory.CreateClientFor(_tenantA);
        _clientB = _factory.CreateClientFor(_tenantB);
        return Task.CompletedTask;
    }

    public async Task DisposeAsync() => await _factory.DisposeAsync();

    private static async Task<List<string?>> Names(HttpClient client)
    {
        var body = await client.GetFromJsonAsync<JsonElement>(Url);
        return body.GetProperty("items").EnumerateArray().Select(a => a.GetProperty("name").GetString()).ToList();
    }

    [Fact]
    public async Task Each_tenant_lists_only_its_own_accounts()
    {
        await _clientA.PostAsJsonAsync(Url, new { name = "Solo de A", kind = "cash", initialBalanceCents = 100 });
        await _clientB.PostAsJsonAsync(Url, new { name = "Solo de B", kind = "cash", initialBalanceCents = 200 });

        var accountsOfA = await Names(_clientA);
        var accountsOfB = await Names(_clientB);

        Assert.Contains("Solo de A", accountsOfA);
        Assert.DoesNotContain("Solo de B", accountsOfA);
        Assert.Contains("Solo de B", accountsOfB);
        Assert.DoesNotContain("Solo de A", accountsOfB);
    }

    [Fact]
    public async Task Two_tenants_can_use_the_same_name()
    {
        var account = new { name = "Ahorros", kind = "cash", initialBalanceCents = 0 };

        Assert.Equal(HttpStatusCode.Created, (await _clientA.PostAsJsonAsync(Url, account)).StatusCode);
        Assert.Equal(HttpStatusCode.Created, (await _clientB.PostAsJsonAsync(Url, account)).StatusCode);
    }

    [Fact]
    public async Task A_tenant_sent_in_the_request_is_ignored()
    {
        var request = new HttpRequestMessage(HttpMethod.Post, $"{Url}?tenantId={_tenantB}")
        {
            Content = JsonContent.Create(new
            {
                name = "Intrusa",
                kind = "cash",
                initialBalanceCents = 0,
                tenantId = _tenantB,
                tenant_id = _tenantB,
            }),
        };
        request.Headers.Add("X-Tenant-Id", _tenantB.ToString());

        await _clientA.SendAsync(request);

        Assert.Contains("Intrusa", await Names(_clientA));
        Assert.DoesNotContain("Intrusa", await Names(_clientB));
    }

    [Fact]
    public async Task An_account_of_another_tenant_is_not_found_and_does_not_change()
    {
        var created = await _clientB.PostAsJsonAsync(
            Url, new { name = "Solo de B", kind = "cash", initialBalanceCents = 200 });
        var id = (await created.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid();
        var changes = new { name = "Cambiada por A", kind = "card", includeInTotal = true };

        await ProblemAssert.Is(await _clientA.GetAsync($"{Url}/{id}"), HttpStatusCode.NotFound, "not_found");
        await ProblemAssert.Is(await _clientA.PutAsJsonAsync($"{Url}/{id}", changes), HttpStatusCode.NotFound, "not_found");
        await ProblemAssert.Is(await _clientA.PostAsync($"{Url}/{id}/archive", null), HttpStatusCode.NotFound, "not_found");

        Assert.Contains("Solo de B", await Names(_clientB));
    }

    [Fact]
    public async Task A_category_of_another_tenant_is_not_visible_nor_can_be_changed()
    {
        const string url = "/api/v1/categories";
        var created = await _clientB.PostAsJsonAsync(url, new { name = "Solo de B", type = "expense", icon = "paw" });
        var id = (await created.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid();

        await ProblemAssert.Is(
            await _clientA.PutAsJsonAsync($"{url}/{id}", new { name = "Cambiada por A", icon = "paw" }),
            HttpStatusCode.NotFound, "not_found");
        await ProblemAssert.Is(await _clientA.DeleteAsync($"{url}/{id}"), HttpStatusCode.NotFound, "not_found");

        Assert.DoesNotContain("Solo de B", await _clientA.GetStringAsync(url));
        Assert.Contains("Solo de B", await _clientB.GetStringAsync(url));
    }

    [Fact]
    public async Task Searching_by_id_does_not_cross_tenants()
    {
        await Names(_clientB);
        await using var dbOfB = _factory.CreateContextFor(_tenantB);
        var accountOfB = await dbOfB.Accounts.Select(a => a.Id).FirstAsync();

        await using var dbOfA = _factory.CreateContextFor(_tenantA);

        Assert.Null(await dbOfA.Accounts.SingleOrDefaultAsync(a => a.Id == accountOfB));
    }

    /// <summary>Falla si alguien agrega una tabla a Finance y olvida el tenant o su filtro.</summary>
    [Fact]
    public async Task Every_table_belongs_to_a_tenant_and_is_filtered()
    {
        await using var db = _factory.CreateContextFor(_tenantA);

        Assert.All(db.Model.GetEntityTypes(), entity =>
        {
            Assert.True(entity.ClrType.IsAssignableTo(typeof(ITenantOwned)), $"{entity.ClrType.Name} no lleva tenant.");
            Assert.True(entity.GetDeclaredQueryFilters().Count > 0, $"{entity.ClrType.Name} no filtra por tenant.");
        });
    }
}
