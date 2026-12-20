using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Una categoría con cuántos movimientos tiene en el mes en curso.</summary>
public sealed record CategoryDetails(Guid Id, string Name, MovementType Type, string Icon, int MonthMovementCount)
{
    public static CategoryDetails From(Category category, int monthMovementCount) =>
        new(category.Id, category.Name, category.Type, category.Icon, monthMovementCount);
}
