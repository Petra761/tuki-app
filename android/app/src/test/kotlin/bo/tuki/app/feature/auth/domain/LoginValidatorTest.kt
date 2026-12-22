package bo.tuki.app.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginValidatorTest {
    @Test
    fun `normalizeEmail quita espacios al inicio y al final`() {
        assertEquals("ana@tuki.test", LoginValidator.normalizeEmail("  ana@tuki.test  "))
    }

    @Test
    fun `isValidEmail acepta correos validos aunque tengan espacios extremos`() {
        assertTrue(LoginValidator.isValidEmail("ana@tuki.test"))
        assertTrue(LoginValidator.isValidEmail("  bruno.vargas@correo.bo  "))
    }

    @Test
    fun `isValidEmail rechaza correos vacios o mal formados`() {
        assertFalse(LoginValidator.isValidEmail(""))
        assertFalse(LoginValidator.isValidEmail("   "))
        assertFalse(LoginValidator.isValidEmail("ana"))
        assertFalse(LoginValidator.isValidEmail("ana@tuki"))
        assertFalse(LoginValidator.isValidEmail("ana @tuki.test"))
        assertFalse(LoginValidator.isValidEmail("@tuki.test"))
    }

    @Test
    fun `isValidPassword exige que no este vacia`() {
        assertFalse(LoginValidator.isValidPassword(""))
        assertTrue(LoginValidator.isValidPassword("Demo1234"))
    }
}
