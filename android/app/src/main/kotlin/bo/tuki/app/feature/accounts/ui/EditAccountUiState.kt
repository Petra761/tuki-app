package bo.tuki.app.feature.accounts.ui

import bo.tuki.app.feature.accounts.domain.AccountInputValidator
import bo.tuki.app.feature.accounts.domain.AccountKind

// Estado del formulario de edición. El saldo llega de la cuenta y nunca se envía
// en el PUT: solo nombre, categoría e includeInTotal.
data class EditAccountUiState(
    val accountId: String = "",
    val isLoading: Boolean = true,
    val loadedName: String = "",
    val loadedKind: AccountKind = AccountKind.CASH,
    val loadedIncludeInTotal: Boolean = true,
    val name: String = "",
    val kind: AccountKind = AccountKind.CASH,
    val includeInTotal: Boolean = true,
    val balanceCents: Long = 0L,
    val archived: Boolean = false,
    val loadError: AccountFormError? = null,
    val nameError: AccountNameError? = null,
    val saveError: AccountFormError? = null,
    val isSaving: Boolean = false,
    val showSlowSaveHint: Boolean = false,
    val saved: Boolean = false,
    val showArchiveDialog: Boolean = false,
    val showDiscardDialog: Boolean = false,
    val discarded: Boolean = false,
    val archivedResult: Boolean = false,
) {
    val hasChanges: Boolean
        get() = name.trim() != loadedName ||
            kind != loadedKind ||
            includeInTotal != loadedIncludeInTotal

    val nameCount: Int get() = name.length.coerceAtMost(AccountInputValidator.NAME_MAX_LENGTH)
}
