package bo.tuki.app.feature.movements.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountInputTest {
    @Test
    fun `convierte lo tecleado a centavos y separa los miles`() {
        assertAmount("", 0L, "0")
        assertAmount("7", 700L, "7")
        assertAmount("12,5", 1_250L, "12,5")
        assertAmount("1234,56", 123_456L, "1.234,56")
        assertAmount(",05", 5L, "0,05")
    }

    @Test
    fun `no pasa del tope del contrato ni de dos decimales`() {
        assertAmount("9999999999,999", MAX_MOVEMENT_CENTS, "99.999.999,99")
    }

    @Test
    fun `ignora ceros a la izquierda y una segunda coma`() {
        assertAmount("005", 500L, "5")
        assertAmount("1,2,3", 123L, "1,23")
    }

    @Test
    fun `borrar quita de a una tecla`() {
        val typed = type("12,5")
        assertEquals("12,", typed.delete().text)
        assertEquals("12", typed.delete().delete().text)
        assertEquals("", AmountInput().delete().text)
    }

    private fun assertAmount(keys: String, cents: Long, formatted: String) {
        val amount = type(keys)
        assertEquals(cents, amount.cents)
        assertEquals(formatted, amount.formatted)
    }

    private fun type(keys: String) = keys.fold(AmountInput()) { amount, key ->
        if (key == ',') amount.comma() else amount.digit(key.digitToInt())
    }

    @Test
    fun `carga un monto guardado sin perder centavos`() {
        val cases = mapOf(
            2_505L to "25,05",
            2_550L to "25,50",
            2_500L to "25",
            -5L to "0,05",
            9_999_999_999L to "99999999,99",
        )
        cases.forEach { (cents, text) ->
            assertEquals(text, AmountInput.of(cents).text)
            assertEquals(kotlin.math.abs(cents), AmountInput.of(cents).cents)
        }
    }
}
