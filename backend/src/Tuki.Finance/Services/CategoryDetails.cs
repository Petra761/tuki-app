using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Una categoría con cuántos movimientos tiene en el mes en curso.</summary>
public sealed record CategoryDetails(Guid Id, string Name, MovementType Type, string Icon, int MonthMovementCount)
{
    /// <summary>Sin movimientos todavía, el conteo es siempre cero. Cambia con TK-76.</summary>
    public static CategoryDetails From(Category category) =>
        new(category.Id, category.Name, category.Type, category.Icon, MonthMovementCount: 0);
}
