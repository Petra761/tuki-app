package bo.tuki.app.feature.accounts.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountInputValidatorTest {
    @Test
    fun `recorta el nombre y detecta los casos validos`() {
        assertEquals("Efectivo", AccountInputValidator.normalizeName("  Efectivo  "))
        assertTrue(AccountInputValidator.isValidName("  Efectivo  "))
        assertTrue(AccountInputValidator.isValidName("a".repeat(50)))
        assertFalse(AccountInputValidator.isValidName("   "))
        assertFalse(AccountInputValidator.isValidName("a".repeat(51)))
    }

    @Test
    fun `valida nombre y saldo al crear`() {
        val valid = NewAccountInput(" Ahorro ", AccountKind.CASH, 1_250L, true)

        assertTrue(AccountInputValidator.validateNew(valid).isEmpty())
        assertEquals(
            mapOf("name" to AccountValidationError.NAME_REQUIRED.name),
            AccountInputValidator.validateNew(valid.copy(name = "   ")),
        )
        assertEquals(
            mapOf("name" to AccountValidationError.NAME_TOO_LONG.name),
            AccountInputValidator.validateNew(valid.copy(name = "a".repeat(51))),
        )
        assertEquals(
            mapOf("initialBalanceCents" to AccountValidationError.AMOUNT_OUT_OF_RANGE.name),
            AccountInputValidator.validateNew(
                valid.copy(
                    initialBalanceCents =
                        MoneyCents.MAX_CENTS + 1,
                ),
            ),
        )
        assertEquals(
            mapOf("initialBalanceCents" to AccountValidationError.AMOUNT_OUT_OF_RANGE.name),
            AccountInputValidator.validateNew(
                valid.copy(
                    initialBalanceCents =
                        -MoneyCents.MAX_CENTS - 1,
                ),
            ),
        )
        assertTrue(
            AccountInputValidator.validateNew(
                valid.copy(initialBalanceCents = -MoneyCents.MAX_CENTS),
            )
                .isEmpty(),
        )
    }

    @Test
    fun `al editar solo valida el nombre`() {
        val valid = UpdateAccountInput(" Tarjeta ", AccountKind.CARD, true)

        assertTrue(AccountInputValidator.validateUpdate(valid).isEmpty())
        assertEquals(
            mapOf("name" to AccountValidationError.NAME_REQUIRED.name),
            AccountInputValidator.validateUpdate(valid.copy(name = "")),
        )
        assertEquals(
            mapOf("name" to AccountValidationError.NAME_TOO_LONG.name),
            AccountInputValidator.validateUpdate(valid.copy(name = "a".repeat(51))),
        )
    }
}
