package bo.tuki.app.feature.movements.domain

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MonthOverviewTest {
    private val december = YearMonth.of(2026, 12)

    @Test
    fun `resume el mes, agrupa por dia y compara con el anterior`() {
        val overview = monthOverview(
            listOf(
                movement("2026-12-10", MovementType.INCOME, 50_000),
                movement("2026-12-10", MovementType.EXPENSE, 8_000),
                movement("2026-12-02", MovementType.EXPENSE, 1_200),
                movement("2026-11-20", MovementType.EXPENSE, 10_000),
            ),
            december,
            type = null,
        )

        assertEquals(50_000L, overview.incomeCents)
        assertEquals(9_200L, overview.expenseCents)
        assertEquals(40_800L, overview.netCents)
        assertEquals(-8, overview.expenseChangePercent)
        assertEquals(listOf(10, 2), overview.days.map { it.date.dayOfMonth })
        assertEquals(listOf(42_000L, -1_200L), overview.days.map { it.netCents })
    }

    @Test
    fun `el filtro de tipo cambia la lista pero no el resumen`() {
        val overview = monthOverview(
            listOf(
                movement("2026-12-10", MovementType.INCOME, 50_000),
                movement("2026-12-09", MovementType.EXPENSE, 8_000),
            ),
            december,
            MovementType.EXPENSE,
        )

        assertEquals(50_000L, overview.incomeCents)
        assertEquals(listOf(9), overview.days.map { it.date.dayOfMonth })
    }

    @Test
    fun `un reembolso resta del gasto y suma al dia`() {
        val overview = monthOverview(
            listOf(
                movement("2026-12-10", MovementType.EXPENSE, 5_000),
                movement("2026-12-10", MovementType.EXPENSE, -2_000),
            ),
            december,
            type = null,
        )

        assertEquals(3_000L, overview.expenseCents)
        assertEquals(-3_000L, overview.days.single().netCents)
    }

    @Test
    fun `sin gastos el mes anterior no hay comparacion`() {
        val overview = monthOverview(emptyList(), december, type = null)

        assertNull(overview.expenseChangePercent)
        assertFalse(overview.hasMovements)
        assertTrue(overview.days.isEmpty())
    }

    private fun movement(date: String, type: MovementType, cents: Long) = Movement(
        id = "$date-$type-$cents",
        type = type,
        amountCents = cents,
        date = LocalDate.parse(date),
        note = null,
        accountId = "a1",
        accountName = "Efectivo",
        categoryId = "c1",
        categoryName = "Comida",
        categoryIcon = "soup",
    )
}
