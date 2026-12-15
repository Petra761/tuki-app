using Tuki.ServiceDefaults;

namespace Tuki.Tests.ServiceDefaults;

public sealed class DotEnvTests
{
    [Fact]
    public void Reads_keys_and_values_like_environment_variables()
    {
        var values = DotEnvExtensions.Parse(
        [
            "# comentario",
            "",
            "Jwt__SigningKey=abc",
            "ConnectionStrings__Identity=Host=localhost;Password=x=y",
            "  POSTGRES_USER = tuki  ",
        ]);

        Assert.Equal("abc", values["Jwt:SigningKey"]);
        Assert.Equal("Host=localhost;Password=x=y", values["ConnectionStrings:Identity"]);
        Assert.Equal("tuki", values["POSTGRES_USER"]);
        Assert.Equal(3, values.Count);
    }

    [Theory]
    [InlineData("CLAVE=\"con espacios\"", "con espacios")]
    [InlineData("CLAVE='simple'", "simple")]
    [InlineData("CLAVE=", "")]
    public void Removes_surrounding_quotes(string line, string expected)
    {
        Assert.Equal(expected, DotEnvExtensions.Parse([line])["CLAVE"]);
    }

    [Theory]
    [InlineData("SIN_IGUAL")]
    [InlineData("=sin-clave")]
    public void Ignores_lines_without_a_key(string line)
    {
        Assert.Empty(DotEnvExtensions.Parse([line]));
    }
}
