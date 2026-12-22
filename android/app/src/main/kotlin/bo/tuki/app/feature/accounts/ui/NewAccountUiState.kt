package bo.tuki.app.feature.accounts.ui

import bo.tuki.app.feature.accounts.domain.AccountInputValidator
import bo.tuki.app.feature.accounts.domain.AccountKind
import kotlin.math.abs

// Estado del formulario de nueva cuenta. El monto viaja como texto mientras se
// escribe y se convierte a centavos al guardar; nunca se usa Double ni Float.
data class NewAccountUiState(
    val kind: AccountKind = AccountKind.CASH,
    val name: String = "",
    val amountText: String = "",
    val isPositive: Boolean = true,
    val includeInTotal: Boolean = true,
    val nameError: AccountNameError? = null,
    val amountExceedsMax: Boolean = false,
    val attemptedSave: Boolean = false,
    val isSaving: Boolean = false,
    val showSlowSaveHint: Boolean = false,
    val saveError: AccountFormError? = null,
    val saved: Boolean = false,
) {
    val canSave: Boolean
        get() = name.isNotBlank() && !amountExceedsMax && !isSaving

    val initialBalanceCents: Long
        get() {
            val cents = abs(AccountAmountInput.toCents(amountText))
            return if (isPositive) cents else -cents
        }

    val nameCount: Int get() = name.length.coerceAtMost(AccountInputValidator.NAME_MAX_LENGTH)
}
