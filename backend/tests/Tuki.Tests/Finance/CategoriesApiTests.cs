using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using Tuki.Tests.Support;

namespace Tuki.Tests.Finance;

/// <summary>Cada test usa un tenant nuevo, así que no dependen unos de otros.</summary>
[Collection(PostgresCollection.Name)]
public sealed class CategoriesApiTests(PostgresFixture postgres) : IAsyncLifetime
{
    private const string Url = "/api/v1/categories";

    private FinanceFactory _factory = null!;
    private HttpClient _client = null!;

    public Task InitializeAsync()
    {
        _factory = new FinanceFactory(postgres);
        _client = _factory.CreateClientFor(Guid.NewGuid());
        return Task.CompletedTask;
    }

    public async Task DisposeAsync() => await _factory.DisposeAsync();

    private Task<HttpResponseMessage> Create(string? name, string? type = "expense", string? icon = "paw") =>
        _client.PostAsJsonAsync(
            Url,
            new
            {
                name,
                type,
                icon,
            }
        );

    private async Task<Guid> CreateAndGetId(string name, string type = "expense")
    {
        var response = await Create(name, type);
        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        return (await response.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid();
    }

    private Task<HttpResponseMessage> Update(Guid id, string name, string icon = "paw") =>
        _client.PutAsJsonAsync($"{Url}/{id}", new { name, icon });

    private async Task<List<JsonElement>> List(string query = "")
    {
        var response = await _client.GetAsync(Url + query);
        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        return (await response.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("items").EnumerateArray().ToList();
    }

    private static List<string?> Values(IEnumerable<JsonElement> categories, string property) =>
        categories.Select(category => category.GetProperty(property).GetString()).ToList();

    [Fact]
    public async Task A_new_tenant_starts_with_the_seed_categories_ordered_by_name()
    {
        var expenses = await List("?type=expense");
        var incomes = await List("?type=income");

        Assert.Equal(
            ["Casa", "Comida", "Compras", "Ocio", "Otros", "Salud", "Servicios", "Transporte"],
            Values(expenses, "name")
        );
        Assert.Equal(["Otros", "Recreo", "Regalos", "Sueldo"], Values(incomes, "name"));
        Assert.Equal(["dots", "pig-money", "gift", "cash"], Values(incomes, "icon"));
        Assert.Equal(12, (await List()).Count);
        Assert.All(expenses, c => Assert.Equal(0, c.GetProperty("monthMovementCount").GetInt32()));
    }

    [Fact]
    public async Task Simultaneous_first_requests_to_accounts_and_categories_seed_once()
    {
        var requests = Enumerable
            .Range(0, 8)
            .Select(i => _client.GetFromJsonAsync<JsonElement>(i % 2 == 0 ? Url : "/api/v1/accounts"));

        var counts = (await Task.WhenAll(requests)).Select(body => body.GetProperty("items").GetArrayLength());

        Assert.Equal([12, 3, 12, 3, 12, 3, 12, 3], counts);
    }

    [Fact]
    public async Task List_with_an_unknown_type_is_validation_problem()
    {
        await ProblemAssert.Is(
            await _client.GetAsync(Url + "?type=otro"),
            HttpStatusCode.BadRequest,
            "validation_error"
        );
    }

    [Fact]
    public async Task Create_returns_the_category_and_lists_it_in_its_type()
    {
        var response = await Create("  Mascotas ", "expense", "paw");

        Assert.Equal(HttpStatusCode.Created, response.StatusCode);
        var category = await response.Content.ReadFromJsonAsync<JsonElement>();
        Assert.Equal("Mascotas", category.GetProperty("name").GetString());
        Assert.Equal("expense", category.GetProperty("type").GetString());
        Assert.Equal("paw", category.GetProperty("icon").GetString());
        Assert.Equal(0, category.GetProperty("monthMovementCount").GetInt32());
        Assert.Contains("Mascotas", Values(await List("?type=expense"), "name"));
        Assert.DoesNotContain("Mascotas", Values(await List("?type=income"), "name"));
    }

    [Theory]
    [InlineData(null, "expense", "paw", "name")]
    [InlineData("   ", "expense", "paw", "name")]
    [InlineData("Una categoría de más de treinta", "expense", "paw", "name")]
    [InlineData("Mascotas", null, "paw", "type")]
    [InlineData("Mascotas", "gasto", "paw", "type")]
    [InlineData("Mascotas", "expense", null, "icon")]
    [InlineData("Mascotas", "expense", "<script>", "icon")]
    public async Task Invalid_data_is_validation_problem_of_that_field(
        string? name,
        string? type,
        string? icon,
        string field
    )
    {
        var problem = await ProblemAssert.Is(
            await Create(name, type, icon),
            HttpStatusCode.BadRequest,
            "validation_error"
        );

        Assert.Equal([field], problem.GetProperty("errors").EnumerateObject().Select(e => e.Name));
    }

    [Fact]
    public async Task Name_is_not_repeated_within_a_type_but_can_be_in_the_other()
    {
        Assert.Equal(HttpStatusCode.Created, (await Create("Ventas", "income")).StatusCode);

        await ProblemAssert.Is(await Create(" VENTAS", "income"), HttpStatusCode.Conflict, "duplicate_name");
        Assert.Equal(HttpStatusCode.Created, (await Create("Ventas", "expense")).StatusCode);
    }

    [Fact]
    public async Task Update_changes_name_and_icon_but_not_the_type()
    {
        var id = await CreateAndGetId("Mascotas");

        var response = await _client.PutAsJsonAsync(
            $"{Url}/{id}",
            new
            {
                name = "Gatos",
                icon = "cat",
                type = "income",
            }
        );

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        var updated = await response.Content.ReadFromJsonAsync<JsonElement>();
        var listed = Assert.Single(await List(), c => c.GetProperty("id").GetGuid() == id);
        Assert.All([updated, listed], category =>
        {
            Assert.Equal("Gatos", category.GetProperty("name").GetString());
            Assert.Equal("cat", category.GetProperty("icon").GetString());
            Assert.Equal("expense", category.GetProperty("type").GetString());
        });
    }

    [Fact]
    public async Task Update_validates_like_create()
    {
        var id = await CreateAndGetId("Mascotas");

        await ProblemAssert.Is(await Update(id, " "), HttpStatusCode.BadRequest, "validation_error");
        await ProblemAssert.Is(await Update(id, "comida"), HttpStatusCode.Conflict, "duplicate_name");
        Assert.Equal(HttpStatusCode.OK, (await Update(id, "MASCOTAS")).StatusCode);
    }

    [Fact]
    public async Task Deleted_category_is_gone_and_seed_categories_do_not_come_back()
    {
        foreach (var category in await List())
        {
            var id = category.GetProperty("id").GetGuid();
            Assert.Equal(HttpStatusCode.NoContent, (await _client.DeleteAsync($"{Url}/{id}")).StatusCode);
            await ProblemAssert.Is(await _client.DeleteAsync($"{Url}/{id}"), HttpStatusCode.NotFound, "not_found");
        }

        Assert.Empty(await List());
    }

    [Fact]
    public async Task Unknown_category_is_not_found_problem()
    {
        await ProblemAssert.Is(await Update(Guid.NewGuid(), "Mascotas"), HttpStatusCode.NotFound, "not_found");
        await ProblemAssert.Is(
            await _client.DeleteAsync($"{Url}/{Guid.NewGuid()}"),
            HttpStatusCode.NotFound,
            "not_found"
        );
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
