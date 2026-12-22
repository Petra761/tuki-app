package bo.tuki.app.feature.movements.domain

import java.time.LocalDate
import java.time.YearMonth

// Lo que muestra la pantalla Movimientos para un mes. El filtro de categorías cambia el
// resumen y la lista; el de tipo, solo la lista.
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
fun monthOverview(
    movements: List<Movement>,
    month: YearMonth,
    type: MovementType?,
    categoryIds: Set<String> = emptySet(),
): MonthOverview {
    val byMonth = movements.matching(type = null, categoryIds).groupBy { YearMonth.from(it.date) }
    val current = byMonth[month].orEmpty()
    val expense = current.totalOf(MovementType.EXPENSE)
    val previousExpense = byMonth[month.minusMonths(1)].orEmpty().totalOf(MovementType.EXPENSE)
    return MonthOverview(
        incomeCents = current.totalOf(MovementType.INCOME),
        expenseCents = expense,
        expenseChangePercent = changePercent(from = previousExpense, to = expense),
        hasMovements = current.isNotEmpty(),
        days = current.matching(type).groupByDay(),
    )
}

// Sin categorías pedidas, valen todas.
internal fun List<Movement>.matching(
    type: MovementType?,
    categoryIds: Set<String> = emptySet(),
): List<Movement> = filter {
    (type == null || it.type == type) && (categoryIds.isEmpty() || it.categoryId in categoryIds)
}

internal fun List<Movement>.groupByDay(): List<MovementDay> =
    groupBy { it.date }.map { (date, rows) -> MovementDay(date, rows) }

private fun List<Movement>.totalOf(type: MovementType): Long =
    filter { it.type == type }.sumOf { it.amountCents }

// Redondeado al entero más cercano, solo con enteros.
private fun changePercent(from: Long, to: Long): Int? {
    if (from <= 0) return null
    val scaled = Math.floorDiv((to - from) * 200 + from, 2 * from)
    return scaled.coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt()
}
