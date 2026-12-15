namespace Tuki.Finance.Domain;

/// <summary>Categorías con las que empieza cada tenant (TK-34). Después cada uno las cambia a su gusto.</summary>
public static class SeedCategories
{
    private static readonly (MovementType Type, string Name, string Icon)[] Definitions =
    [
        (MovementType.Expense, "Comida", "soup"),
        (MovementType.Expense, "Transporte", "bus"),
        (MovementType.Expense, "Servicios", "bulb"),
        (MovementType.Expense, "Ocio", "movie"),
        (MovementType.Expense, "Casa", "home"),
        (MovementType.Expense, "Salud", "heart"),
        (MovementType.Expense, "Compras", "shopping-bag"),
        (MovementType.Expense, "Otros", "dots"),
        (MovementType.Income, "Sueldo", "cash"),
        (MovementType.Income, "Recreo", "pig-money"),
        (MovementType.Income, "Regalos", "gift"),
        (MovementType.Income, "Otros", "dots"),
    ];

    public static IEnumerable<Category> For(Guid tenantId, DateTimeOffset now) =>
        Definitions.Select(seed => new Category
        {
            Id = Guid.CreateVersion7(now),
            TenantId = tenantId,
            Name = seed.Name,
            Type = seed.Type,
            Icon = seed.Icon,
            CreatedAt = now,
        });
}
