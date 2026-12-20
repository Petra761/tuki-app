namespace Tuki.ServiceDefaults;

public static class PostgresConnectionString
{
    /// <summary>
    /// Render entrega la conexión como una URL <c>postgresql://</c> con usuario, clave, host y base, y
    /// Npgsql pide pares <c>Host=...;Port=...</c>. Si el valor es una URL la convierte; si ya son pares, o es
    /// nulo, lo deja igual.
    /// </summary>
    public static string? Normalize(string? value)
    {
        if (
            string.IsNullOrWhiteSpace(value)
            || !(
                value.StartsWith("postgres://", StringComparison.OrdinalIgnoreCase)
                || value.StartsWith("postgresql://", StringComparison.OrdinalIgnoreCase)
            )
        )
        {
            return value;
        }

        var url = new Uri(value);
        var credentials = url.UserInfo.Split(':', 2);
        var parts = new List<string>
        {
            $"Host={url.Host}",
            $"Port={(url.IsDefaultPort ? 5432 : url.Port)}",
            $"Database={Uri.UnescapeDataString(url.AbsolutePath.TrimStart('/'))}",
            $"Username={Uri.UnescapeDataString(credentials[0])}",
        };

        if (credentials.Length > 1)
        {
            // Las comillas protegen una clave con ";" o "=".
            parts.Add($"Password=\"{Uri.UnescapeDataString(credentials[1]).Replace("\"", "\"\"")}\"");
        }

        return string.Join(';', parts);
    }
}
