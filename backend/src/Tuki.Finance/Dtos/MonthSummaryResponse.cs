using System.Globalization;
using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Esquema MonthSummary del contrato.</summary>
public sealed record MonthSummaryResponse(
    string Month,
    long IncomeCents,
    long ExpenseCents,
    long NetCents,
    long PreviousIncomeCents,
    long PreviousExpenseCents,
    IReadOnlyList<CategoryTotalResponse> ByCategory
)
{
    public static MonthSummaryResponse From(MonthSummary summary) =>
        new(
            summary.FirstDay.ToString("yyyy-MM", CultureInfo.InvariantCulture),
            summary.IncomeCents,
            summary.ExpenseCents,
            summary.NetCents,
            summary.PreviousIncomeCents,
            summary.PreviousExpenseCents,
            summary.ByCategory.Select(CategoryTotalResponse.From).ToList()
        );
}

public sealed record CategoryTotalResponse(Guid CategoryId, string Name, string Icon, string Type, long TotalCents)
{
    public static CategoryTotalResponse From(CategoryTotal total) =>
        new(total.CategoryId, total.Name, total.Icon, total.Type.ToCode(), total.TotalCents);
}
