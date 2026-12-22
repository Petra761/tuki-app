package bo.tuki.app.feature.movements.domain

import java.time.LocalDate
import java.time.YearMonth

// Lo que muestra la pantalla Movimientos para un mes. El resumen cuenta todo el mes; el
// filtro de tipo solo cambia la lista.
data class MonthOverview(
    val incomeCents: Long,
    val expenseCents: Long,
    // Cambio de los gastos frente al mes anterior, en porcentaje. Nulo si no hay con qué
    // comparar.
    val expenseChangePercent: Int?,
    val hasMovements: Boolean,
    val days: List<MovementDay>,
) {
    val netCents: Long get() = incomeCents - expenseCents
}

data class MovementDay(val date: LocalDate, val movements: List<Movement>) {
    val netCents: Long get() = movements.sumOf { it.balanceEffectCents }
}

// `movements` trae el mes pedido y el anterior, del más reciente al más antiguo.
fun monthOverview(movements: List<Movement>, month: YearMonth, type: MovementType?): MonthOverview {
    val byMonth = movements.groupBy { YearMonth.from(it.date) }
    val current = byMonth[month].orEmpty()
    val expense = current.totalOf(MovementType.EXPENSE)
    val previousExpense = byMonth[month.minusMonths(1)].orEmpty().totalOf(MovementType.EXPENSE)
    return MonthOverview(
        incomeCents = current.totalOf(MovementType.INCOME),
        expenseCents = expense,
        expenseChangePercent = changePercent(from = previousExpense, to = expense),
        hasMovements = current.isNotEmpty(),
        days = current.filter { type == null || it.type == type }
            .groupBy { it.date }
            .map { (date, rows) -> MovementDay(date, rows) },
    )
}

private fun List<Movement>.totalOf(type: MovementType): Long =
    filter { it.type == type }.sumOf { it.amountCents }

// Redondeado al entero más cercano, solo con enteros.
private fun changePercent(from: Long, to: Long): Int? {
    if (from <= 0) return null
    val scaled = Math.floorDiv((to - from) * 200 + from, 2 * from)
    return scaled.coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt()
}
