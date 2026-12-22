package bo.tuki.app.feature.accounts.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyCentsTest {
    @Test
    fun `formatea bolivianos con miles y dos decimales`() {
        assertEquals("Bs 4.486,25", MoneyCents.format(448_625L, "Bs"))
        assertEquals("Bs 0,00", MoneyCents.format(0L, "Bs"))
        assertEquals("Bs 99.999.999,99", MoneyCents.format(MoneyCents.MAX_CENTS, "Bs"))
    }

    @Test
    fun `muestra el signo menos tipografico y el signo mas opcional`() {
        assertEquals("− Bs 620,00", MoneyCents.format(-62_000L, "Bs"))
        assertEquals("Bs 300,00", MoneyCents.format(30_000L, "Bs"))
        assertEquals("+ Bs 300,00", MoneyCents.format(30_000L, "Bs", showPositiveSign = true))
    }

    @Test
    fun `interpreta coma punto miles y signo menos`() {
        assertEquals(448_625L, MoneyCents.parseToCents("4.486,25"))
        assertEquals(448_625L, MoneyCents.parseToCents("4486.25"))
        assertEquals(150_000L, MoneyCents.parseToCents("1.500"))
        assertEquals(123_456L, MoneyCents.parseToCents("1.234,56"))
        assertEquals(30_000L, MoneyCents.parseToCents("Bs 300,00"))
        assertEquals(-62_000L, MoneyCents.parseToCents("−620,00"))
        assertEquals(-62_000L, MoneyCents.parseToCents("-620"))
    }

    @Test
    fun `un campo vacio es cero y un texto invalido no se convierte`() {
        assertEquals(0L, MoneyCents.parseToCents(""))
        assertEquals(0L, MoneyCents.parseToCents("   "))
        assertNull(MoneyCents.parseToCents("abc"))
    }
}
