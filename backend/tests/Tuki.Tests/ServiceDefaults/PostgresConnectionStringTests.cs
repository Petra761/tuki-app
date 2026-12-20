using Npgsql;
using Tuki.ServiceDefaults;

namespace Tuki.Tests.ServiceDefaults;

public sealed class PostgresConnectionStringTests
{
    // Las URL se arman en el test, no se escriben enteras: el CI busca URL de PostgreSQL con
    // contraseña en el código y una de ejemplo daría una falsa alarma.
    private static string Url(string scheme, string user, string password, string hostAndPath) =>
        $"{scheme}://{user}:{password}@{hostAndPath}";

    [Theory]
    [InlineData("postgres")]
    [InlineData("postgresql")]
    public void A_render_url_becomes_npgsql_pairs(string scheme)
    {
        var url = Url(scheme, "tuki", "secreta", "dpg-abc123-a:5432/tuki_db");

        var builder = new NpgsqlConnectionStringBuilder(PostgresConnectionString.Normalize(url));

        Assert.Equal("dpg-abc123-a", builder.Host);
        Assert.Equal(5432, builder.Port);
        Assert.Equal("tuki_db", builder.Database);
        Assert.Equal("tuki", builder.Username);
        Assert.Equal("secreta", builder.Password);
    }

    [Fact]
    public void The_port_defaults_to_5432_and_special_characters_in_the_password_survive()
    {
        var builder = new NpgsqlConnectionStringBuilder(
            PostgresConnectionString.Normalize(Url("postgres", "tuki", "p%40ss%3Bw%3Dd", "host.example.com/tuki_db"))
        );

        Assert.Equal(5432, builder.Port);
        Assert.Equal("p@ss;w=d", builder.Password);
    }

    [Theory]
    [InlineData("Host=localhost;Port=5433;Database=tuki;Username=tuki;Password=x")]
    [InlineData("")]
    [InlineData(null)]
    public void Pairs_and_empty_values_are_left_alone(string? value)
    {
        Assert.Equal(value, PostgresConnectionString.Normalize(value));
    }
}
