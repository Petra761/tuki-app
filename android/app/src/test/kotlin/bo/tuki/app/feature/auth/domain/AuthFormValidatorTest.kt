package bo.tuki.app.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthFormValidatorTest {
    @Test
    fun `el correo ignora espacios al inicio y al final`() {
        assertTrue(AuthFormValidator.isValidEmail("  ana@tuki.test  "))
        assertFalse(AuthFormValidator.isValidEmail("no-es-correo"))
        assertFalse(AuthFormValidator.isValidEmail("ana@"))
        assertFalse(AuthFormValidator.isValidEmail("ana @tuki.test"))
    }

    @Test
    fun `la contraseña exige ocho caracteres solo al crear cuenta`() {
        assertTrue(AuthFormValidator.isValidPassword("123", AuthMode.LOGIN))
        assertFalse(AuthFormValidator.isValidPassword("", AuthMode.LOGIN))
        assertFalse(AuthFormValidator.isValidPassword("1234567", AuthMode.REGISTER))
        assertTrue(AuthFormValidator.isValidPassword("12345678", AuthMode.REGISTER))
        assertEquals(3, AuthFormValidator.remainingPasswordChars("12345"))
        assertEquals(0, AuthFormValidator.remainingPasswordChars("123456789"))
    }

    @Test
    fun `detecta contraseñas distintas cuando ya tienen el mismo largo o al enviar`() {
        assertFalse(
            AuthFormValidator.shouldShowConfirmMismatch("12345678", "123", submitted = false),
        )
        assertTrue(
            AuthFormValidator.shouldShowConfirmMismatch("12345678", "12345679", submitted = false),
        )
        assertTrue(AuthFormValidator.shouldShowConfirmMismatch("12345678", "", submitted = true))
        assertFalse(
            AuthFormValidator.shouldShowConfirmMismatch("12345678", "12345678", submitted = true),
        )
        assertTrue(AuthFormValidator.passwordsMatch("12345678", "12345678"))
    }

    @Test
    fun `devuelve el primer campo con error en el orden de pantalla`() {
        assertEquals(
            AuthField.NAME,
            AuthFormValidator.firstInvalidField(AuthMode.REGISTER, "  ", "mal", "", ""),
        )
        assertEquals(
            AuthField.EMAIL,
            AuthFormValidator.firstInvalidField(AuthMode.LOGIN, "", "mal", "", ""),
        )
        assertEquals(
            AuthField.PASSWORD,
            AuthFormValidator.firstInvalidField(
                AuthMode.REGISTER,
                "Ana",
                "ana@tuki.test",
                "1234",
                "1234",
            ),
        )
        assertEquals(
            AuthField.CONFIRM_PASSWORD,
            AuthFormValidator.firstInvalidField(
                AuthMode.REGISTER,
                "Ana",
                "ana@tuki.test",
                "12345678",
                "otra",
            ),
        )
        assertNull(
            AuthFormValidator.firstInvalidField(
                AuthMode.REGISTER,
                "Ana",
                "ana@tuki.test",
                "12345678",
                "12345678",
            ),
        )
    }
}
