using Testcontainers.PostgreSql;

namespace Tuki.Tests.Support;

/// <summary>
/// Un PostgreSQL real en Docker, compartido por los tests de la colección "postgres".
/// Necesita Docker en marcha, en local y en el CI.
/// </summary>
public sealed class PostgresFixture : IAsyncLifetime
{
    private readonly PostgreSqlContainer _container = new PostgreSqlBuilder("postgres:17-alpine").Build();

    public string ConnectionString => _container.GetConnectionString();

    public Task InitializeAsync() => _container.StartAsync();

    public Task DisposeAsync() => _container.DisposeAsync().AsTask();
}

[CollectionDefinition(Name)]
public sealed class PostgresCollection : ICollectionFixture<PostgresFixture>
{
    public const string Name = "postgres";
}
