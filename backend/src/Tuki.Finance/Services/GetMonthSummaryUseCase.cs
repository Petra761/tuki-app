using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>
/// Ver el resumen de un mes (TK-84). Cuenta los movimientos de todas las cuentas activas,
/// también los de las que la persona dejó fuera del saldo total.
/// </summary>
public sealed class GetMonthSummaryUseCase(IMovementRepository movements)
{
    /// <param name="firstDay">Primer día del mes.</param>
    /// <param name="accountId">Solo los de esa cuenta, aunque esté archivada.</param>
    /// <param name="cancellationToken">Para cancelar la consulta.</param>
    public async Task<MonthSummary> ExecuteAsync(
        DateOnly firstDay,
        Guid? accountId,
        CancellationToken cancellationToken
    )
    {
        var current = await TotalsOfMonthAsync(firstDay, accountId, cancellationToken);
        var previous = await TotalsOfMonthAsync(firstDay.AddMonths(-1), accountId, cancellationToken);

        return new MonthSummary(
            firstDay,
            IncomeCents: Sum(current, MovementType.Income),
            ExpenseCents: Sum(current, MovementType.Expense),
            PreviousIncomeCents: Sum(previous, MovementType.Income),
            PreviousExpenseCents: Sum(previous, MovementType.Expense),
            ByCategory: current
                .OrderBy(category => category.Type)
                .ThenByDescending(category => category.TotalCents)
                .ThenBy(category => category.Name, StringComparer.InvariantCultureIgnoreCase)
                .ToList()
        );
    }

    private Task<IReadOnlyList<CategoryTotal>> TotalsOfMonthAsync(
        DateOnly firstDay,
        Guid? accountId,
        CancellationToken cancellationToken
    )
    {
        var lastDay = new DateOnly(firstDay.Year, firstDay.Month, DateTime.DaysInMonth(firstDay.Year, firstDay.Month));
        return movements.GetTotalsByCategoryAsync(firstDay, lastDay, accountId, cancellationToken);
    }

    private static long Sum(IEnumerable<CategoryTotal> totals, MovementType type) =>
        totals.Where(category => category.Type == type).Sum(category => category.TotalCents);
}

/// <param name="FirstDay">Primer día del mes.</param>
/// <param name="IncomeCents">Ingresos del mes.</param>
/// <param name="ExpenseCents">Gastos del mes, en positivo.</param>
/// <param name="PreviousIncomeCents">Ingresos del mes anterior.</param>
/// <param name="PreviousExpenseCents">Gastos del mes anterior.</param>
/// <param name="ByCategory">Primero los gastos y, dentro de cada tipo, de mayor a menor.</param>
public sealed record MonthSummary(
    DateOnly FirstDay,
    long IncomeCents,
    long ExpenseCents,
    long PreviousIncomeCents,
    long PreviousExpenseCents,
    IReadOnlyList<CategoryTotal> ByCategory
)
{
    public long NetCents => IncomeCents - ExpenseCents;
}

/// <summary>
/// Suma de los montos de una categoría tal como se registraron. Es negativa si los reembolsos
/// superan a los gastos.
/// </summary>
public sealed record CategoryTotal(Guid CategoryId, string Name, string Icon, MovementType Type, long TotalCents);
