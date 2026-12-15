using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Esquema Category del contrato.</summary>
public sealed record CategoryResponse(Guid Id, string Name, string Type, string Icon, int MonthMovementCount)
{
    public static CategoryResponse From(CategoryDetails category) =>
        new(category.Id, category.Name, category.Type.ToCode(), category.Icon, category.MonthMovementCount);
}

/// <summary>Respuesta de GET /categories.</summary>
public sealed record CategoryListResponse(IReadOnlyList<CategoryResponse> Items);
