package bo.tuki.app.feature.movements.domain

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MovementSearchTest {
    private val movements = listOf(
        movement("1", "Almuerzo en el café", "Comida"),
        movement("2", null, "Educación"),
        movement("3", "Taxi", "Transporte"),
        movement("4", "Devuelto", "Comida", MovementType.INCOME),
    )

    @Test
    fun `busca en nota y categoria sin tildes ni mayusculas`() {
        assertEquals(listOf("1"), idsFor("CAFE"))
        assertEquals(listOf("2"), idsFor("educacion"))
        assertEquals(listOf("1", "4"), idsFor("comida"))
    }

    @Test
    fun `con varias palabras tienen que estar todas`() {
        assertEquals(listOf("1"), idsFor("  comida   almuerzo "))
        assertTrue(idsFor("comida taxi").isEmpty())
    }

    @Test
    fun `sin texto no muestra nada y los filtros se suman`() {
        assertTrue(idsFor("   ").isEmpty())
        assertEquals(listOf("4"), idsFor("comida", MovementType.INCOME))
        assertTrue(idsFor("comida", categoryIds = setOf("Transporte")).isEmpty())
    }

    @Test
    fun `el calendario empieza en lunes y completa las semanas`() {
        // El 1 de diciembre de 2026 es martes.
        val weeks = calendarWeeks(YearMonth.of(2026, 12))
        assertEquals(listOf(null, 1, 2, 3, 4, 5, 6), weeks.first().map { it?.dayOfMonth })
        assertEquals(listOf(28, 29, 30, 31, null, null, null), weeks.last().map { it?.dayOfMonth })
        assertTrue(weeks.all { it.size == 7 })
        // Febrero de 2027 ocupa cuatro semanas justas.
        assertEquals(4, calendarWeeks(YearMonth.of(2027, 2)).size)
    }

    private fun idsFor(
        query: String,
        type: MovementType? = null,
        categoryIds: Set<String> = emptySet(),
    ) = searchMovements(movements, query, type, categoryIds).flatMap { it.movements }.map { it.id }

    private fun movement(
        id: String,
        note: String?,
        category: String,
        type: MovementType = MovementType.EXPENSE,
    ) = Movement(
        id = id,
        type = type,
        amountCents = 1_000L,
        date = LocalDate.of(2026, 12, 10),
        note = note,
        accountId = "a1",
        accountName = "Efectivo",
        categoryId = category,
        categoryName = category,
        categoryIcon = "soup",
    )
}
