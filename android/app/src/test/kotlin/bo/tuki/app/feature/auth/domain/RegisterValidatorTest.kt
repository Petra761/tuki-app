package bo.tuki.app.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterValidatorTest {
    @Test
    fun `valida nombre recortado entre 1 y 50 caracteres`() {
        assertEquals("Carla Soto", RegisterValidator.normalizeName("  Carla Soto  "))
        assertFalse(RegisterValidator.isValidName(""))
        assertFalse(RegisterValidator.isValidName("   "))
        assertTrue(RegisterValidator.isValidName("Carla"))
        assertTrue(RegisterValidator.isValidName("a".repeat(50)))
        assertFalse(RegisterValidator.isValidName("a".repeat(51)))
    }

    @Test
    fun `valida longitud minima de contrasena y calcula faltantes`() {
        assertFalse(RegisterValidator.isValidPassword("1234567"))
        assertTrue(RegisterValidator.isValidPassword("12345678"))
        assertEquals(8, RegisterValidator.missingPasswordChars(""))
        assertEquals(3, RegisterValidator.missingPasswordChars("12345"))
        assertEquals(0, RegisterValidator.missingPasswordChars("12345678"))
        assertEquals(0, RegisterValidator.missingPasswordChars("1234567890"))
    }

    @Test
    fun `muestra error de confirmacion al enviar o al alcanzar el largo de la clave`() {
        assertFalse(
            RegisterValidator.shouldShowPasswordMismatch(
                "clave123",
                "cla",
                attemptedSubmit = false,
            ),
        )
        assertTrue(
            RegisterValidator.shouldShowPasswordMismatch(
                "clave123",
                "clave999",
                attemptedSubmit = false,
            ),
        )
        assertTrue(
            RegisterValidator.shouldShowPasswordMismatch("clave123", "", attemptedSubmit = true),
        )
        assertFalse(
            RegisterValidator.shouldShowPasswordMismatch(
                "clave123",
                "clave123",
                attemptedSubmit = true,
            ),
        )
    }
}
