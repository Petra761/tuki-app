package bo.tuki.app.feature.accounts.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountInputValidator
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.ArchiveAccountUseCase
import bo.tuki.app.feature.accounts.domain.GetAccountUseCase
import bo.tuki.app.feature.accounts.domain.UpdateAccountInput
import bo.tuki.app.feature.accounts.domain.UpdateAccountUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Carga la cuenta, guarda los cambios y archiva. El 401 lo maneja AuthInterceptor.
class EditAccountViewModel(
    private val getAccountUseCase: GetAccountUseCase,
    private val updateAccountUseCase: UpdateAccountUseCase,
    private val archiveAccountUseCase: ArchiveAccountUseCase,
    private val coroutineScope: CoroutineScope? = null,
    private val slowSaveDelayMs: Long = 8_000L,
) : ViewModel() {
    private val scope: CoroutineScope
        get() = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(EditAccountUiState())
    val uiState: StateFlow<EditAccountUiState> = _uiState.asStateFlow()

    private var slowHintJob: Job? = null

    fun load(accountId: String) {
        _uiState.update { it.copy(accountId = accountId, isLoading = true, loadError = null) }
        scope.launch {
            when (val result = getAccountUseCase(accountId)) {
                is AccountsResult.Success -> _uiState.update { state ->
                    state.copyFrom(result.value)
                }

                is AccountsResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, loadError = result.error.toFormError())
                }
            }
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update {
            it.copy(
                name = name.take(AccountInputValidator.NAME_MAX_LENGTH),
                nameError = null,
                saveError = null,
            )
        }
    }

    fun onKindChanged(kind: AccountKind) {
        _uiState.update { it.copy(kind = kind, nameError = null, saveError = null) }
    }

    fun onIncludeInTotalChanged(includeInTotal: Boolean) {
        _uiState.update { it.copy(includeInTotal = includeInTotal) }
    }

    // Devuelve true cuando se puede cerrar directo; si hay cambios, abre el diálogo.
    fun onCloseRequested(): Boolean {
        if (!_uiState.value.hasChanges) return true
        _uiState.update { it.copy(showDiscardDialog = true) }
        return false
    }

    fun dismissDiscardDialog() {
        _uiState.update { it.copy(showDiscardDialog = false) }
    }

    fun confirmDiscard() {
        _uiState.update { it.copy(showDiscardDialog = false, discarded = true) }
    }

    fun requestArchive() {
        _uiState.update { it.copy(showArchiveDialog = true) }
    }

    fun dismissArchiveDialog() {
        _uiState.update { it.copy(showArchiveDialog = false) }
    }

    fun confirmArchive() {
        val accountId = _uiState.value.accountId
        _uiState.update { it.copy(showArchiveDialog = false, isSaving = true, saveError = null) }
        scope.launch {
            when (val result = archiveAccountUseCase(accountId)) {
                is AccountsResult.Success -> _uiState.update {
                    it.copy(isSaving = false, archivedResult = true)
                }

                is AccountsResult.Failure -> _uiState.update {
                    it.copy(isSaving = false, saveError = result.error.toFormError())
                }
            }
        }
    }

    fun onSave() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.update { it.copy(nameError = AccountNameError.REQUIRED) }
            return
        }
        startSlowHint()
        _uiState.update { it.copy(isSaving = true, saveError = null, showSlowSaveHint = false) }
        scope.launch {
            val result = updateAccountUseCase(
                accountId = state.accountId,
                input = UpdateAccountInput(
                    name = state.name,
                    kind = state.kind,
                    includeInTotal = state.includeInTotal,
                ),
            )
            slowHintJob?.cancel()
            _uiState.update { current ->
                when (result) {
                    is AccountsResult.Success -> current.copy(
                        isSaving = false,
                        showSlowSaveHint = false,
                        saved = true,
                        loadedName = result.value.name,
                        loadedKind = result.value.kind,
                        loadedIncludeInTotal = result.value.includeInTotal,
                    )

                    is AccountsResult.Failure -> current.copy(
                        isSaving = false,
                        showSlowSaveHint = false,
                        saveError = result.error.toFormError(),
                        nameError = when (result.error) {
                            is AccountsError.Validation -> {
                                result.error.fieldErrors["name"].toAccountNameError()
                            }

                            AccountsError.DuplicateName -> AccountNameError.DUPLICATE

                            else -> null
                        },
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(saveError = null, nameError = null) }
    }

    private fun startSlowHint() {
        slowHintJob?.cancel()
        slowHintJob = scope.launch {
            delay(slowSaveDelayMs)
            _uiState.update { state ->
                if (state.isSaving) state.copy(showSlowSaveHint = true) else state
            }
        }
    }

    private fun EditAccountUiState.copyFrom(account: Account) = copy(
        isLoading = false,
        loadedName = account.name,
        loadedKind = account.kind,
        loadedIncludeInTotal = account.includeInTotal,
        name = account.name,
        kind = account.kind,
        includeInTotal = account.includeInTotal,
        balanceCents = account.balanceCents,
        archived = account.archived,
    )

    override fun onCleared() {
        slowHintJob?.cancel()
        super.onCleared()
    }
}
