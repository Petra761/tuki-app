extern alias finance;

using finance::Tuki.Finance.Application;
using finance::Tuki.Finance.Domain;

namespace Tuki.Tests.Finance;

/// <summary>Movimientos en memoria para los tests de casos de uso.</summary>
internal sealed class FakeMovements : IMovementRepository
{
    public List<Movement> Items { get; } = [];

    public Task AddAsync(Movement movement, CancellationToken cancellationToken)
    {
        Items.Add(movement);
        return Task.CompletedTask;
    }

    public Task<Movement?> FindAsync(Guid id, CancellationToken cancellationToken) =>
        Task.FromResult(Items.SingleOrDefault(m => m.Id == id));

    public Task UpdateAsync(Movement movement, CancellationToken cancellationToken) => Task.CompletedTask;

    public Task<bool> DeleteAsync(Guid id, CancellationToken cancellationToken) =>
        Task.FromResult(Items.RemoveAll(m => m.Id == id) == 1);

    /// <summary>Cruza con cuentas y categorías: se prueba con PostgreSQL.</summary>
    public Task<MovementDetails?> FindDetailsAsync(Guid id, CancellationToken cancellationToken) =>
        throw new NotSupportedException();

    /// <summary>El orden y los filtros son de la consulta: se prueban con PostgreSQL.</summary>
    public Task<IReadOnlyList<MovementDetails>> ListAsync(MovementFilter filter, CancellationToken cancellationToken) =>
        throw new NotSupportedException();

    public Task<long> GetNetCentsAsync(Guid accountId, CancellationToken cancellationToken) =>
        Task.FromResult(Items.Where(m => m.AccountId == accountId).Sum(NetCents));

    public Task<IReadOnlyDictionary<Guid, long>> GetNetCentsByAccountAsync(CancellationToken cancellationToken) =>
        Task.FromResult<IReadOnlyDictionary<Guid, long>>(
            Items.GroupBy(m => m.AccountId).ToDictionary(group => group.Key, group => group.Sum(NetCents))
        );

    public Task<int> CountInCategoryAsync(Guid categoryId, CancellationToken cancellationToken) =>
        Task.FromResult(Items.Count(m => m.CategoryId == categoryId));

    public Task<IReadOnlyDictionary<Guid, int>> CountByCategorySinceAsync(
        DateOnly firstDay,
        CancellationToken cancellationToken
    ) =>
        Task.FromResult<IReadOnlyDictionary<Guid, int>>(
            Items.Where(m => m.Date >= firstDay).GroupBy(m => m.CategoryId).ToDictionary(g => g.Key, g => g.Count())
        );

    /// <summary>Cruza con cuentas y categorías: se prueba con PostgreSQL.</summary>
    public Task<IReadOnlyList<CategoryTotal>> GetTotalsByCategoryAsync(
        DateOnly firstDay,
        DateOnly lastDay,
        Guid? accountId,
        CancellationToken cancellationToken
    ) => throw new NotSupportedException();

    private static long NetCents(Movement movement) =>
        movement.Type == MovementType.Income ? movement.AmountCents : -movement.AmountCents;
}
