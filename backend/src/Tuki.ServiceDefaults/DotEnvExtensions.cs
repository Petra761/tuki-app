using Microsoft.AspNetCore.Builder;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.Configuration.EnvironmentVariables;
using Microsoft.Extensions.Configuration.Memory;
using Microsoft.Extensions.Hosting;

namespace Tuki.ServiceDefaults;

public static class DotEnvExtensions
{
    public const string FileName = ".env";

    /// <summary>
    /// En desarrollo, lee los secretos locales de backend/.env (ver backend/.env.example).
    /// Una variable de entorno real gana sobre el archivo. En producción no se lee: allí los
    /// valores llegan como variables de entorno del servicio.
    /// </summary>
    public static WebApplicationBuilder AddDotEnv(this WebApplicationBuilder builder)
    {
        // Los tests lo apagan para no depender del .env de quien los corre.
        if (!builder.Environment.IsDevelopment() || !builder.Configuration.GetValue("DotEnv:Enabled", true))
        {
            return builder;
        }

        var path = FindFile(builder.Environment.ContentRootPath);
        if (path is null)
        {
            return builder;
        }

        var values = Parse(File.ReadAllLines(path));
        var sources = builder.Configuration.Sources;
        var environmentIndex = sources
            .Select((source, index) => (source, index))
            .Where(pair => pair.source is EnvironmentVariablesConfigurationSource)
            .Select(pair => pair.index)
            .DefaultIfEmpty(sources.Count)
            .First();

        // Antes de las variables de entorno, para que estas sigan ganando.
        sources.Insert(environmentIndex, new MemoryConfigurationSource { InitialData = values });
        return builder;
    }

    /// <summary>Busca el .env desde la carpeta del servicio hacia arriba, sin salir del repositorio.</summary>
    private static string? FindFile(string startDirectory)
    {
        for (var directory = new DirectoryInfo(startDirectory); directory is not null; directory = directory.Parent)
        {
            var candidate = Path.Combine(directory.FullName, FileName);
            if (File.Exists(candidate))
            {
                return candidate;
            }

            if (
                Directory.Exists(Path.Combine(directory.FullName, ".git"))
                || File.Exists(Path.Combine(directory.FullName, ".git"))
            )
            {
                return null;
            }
        }

        return null;
    }

    /// <summary>
    /// Formato CLAVE=valor, una por línea. Ignora líneas vacías y comentarios con #.
    /// Jwt__SigningKey se lee como Jwt:SigningKey, igual que una variable de entorno.
    /// </summary>
    public static Dictionary<string, string?> Parse(IEnumerable<string> lines)
    {
        var values = new Dictionary<string, string?>(StringComparer.OrdinalIgnoreCase);
        foreach (var rawLine in lines)
        {
            var line = rawLine.Trim();
            if (line.Length == 0 || line.StartsWith('#'))
            {
                continue;
            }

            var separator = line.IndexOf('=');
            if (separator <= 0)
            {
                continue;
            }

            var key = line[..separator].Trim().Replace("__", ":", StringComparison.Ordinal);
            var value = line[(separator + 1)..].Trim();
            if (value.Length >= 2 && (value[0] == '"' || value[0] == '\'') && value[^1] == value[0])
            {
                value = value[1..^1];
            }

            values[key] = value;
        }

        return values;
    }
}
