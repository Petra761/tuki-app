package bo.tuki.app.feature.accounts.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.accounts.domain.AccountInputValidator
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.CreateAccountUseCase
import bo.tuki.app.feature.accounts.domain.NewAccountInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Coordina el formulario de nueva cuenta. Valida local primero; el backend vuelve
// a validar y detecta nombres repetidos.
class NewAccountViewModel(
    private val createAccountUseCase: CreateAccountUseCase,
    private val coroutineScope: CoroutineScope? = null,
    private val slowSaveDelayMs: Long = 8_000L,
) : ViewModel() {
    private val scope: CoroutineScope
        get() = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(NewAccountUiState())
    val uiState: StateFlow<NewAccountUiState> = _uiState.asStateFlow()

    private var slowHintJob: Job? = null

    // La categoría viene de la tarjeta "Agregar" o del botón `+` de la cabecera.
    fun setInitialKind(kind: AccountKind?) {
        if (kind != null) _uiState.update { it.copy(kind = kind) }
    }

    fun onKindChanged(kind: AccountKind) {
        _uiState.update { it.copy(kind = kind, nameError = null, saveError = null) }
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

    fun onAmountChanged(raw: String, pasted: Boolean = false) {
        val negative = AccountAmountInput.hasMinus(raw)
        if (negative && !pasted) {
            _uiState.update { it.copy(isPositive = false, saveError = null) }
            return
        }
        _uiState.update { state ->
            state.copy(
                amountText = AccountAmountInput.sanitize(raw, pasted),
                amountExceedsMax = AccountAmountInput.exceedsMax(raw),
                isPositive = if (negative) false else state.isPositive,
                saveError = null,
            )
        }
    }

    fun onDirectionChanged(positive: Boolean) {
        _uiState.update { it.copy(isPositive = positive) }
    }

    fun onIncludeInTotalChanged(includeInTotal: Boolean) {
        _uiState.update { it.copy(includeInTotal = includeInTotal) }
    }

    fun onSave() {
        val state = _uiState.value
        val nameError = if (state.name.isBlank()) AccountNameError.REQUIRED else null
        if (nameError != null || state.amountExceedsMax) {
            _uiState.update { it.copy(attemptedSave = true, nameError = nameError) }
            return
        }
        save(
            NewAccountInput(
                name = state.name,
                kind = state.kind,
                initialBalanceCents = state.initialBalanceCents,
                includeInTotal = state.includeInTotal,
            ),
        )
    }

    fun clearError() {
        _uiState.update { it.copy(saveError = null, nameError = null) }
    }

    private fun save(input: NewAccountInput) {
        _uiState.update { it.copy(isSaving = true, showSlowSaveHint = false, saveError = null) }
        slowHintJob?.cancel()
        slowHintJob = scope.launch {
            delay(slowSaveDelayMs)
            _uiState.update { state ->
                if (state.isSaving) state.copy(showSlowSaveHint = true) else state
            }
        }

        scope.launch {
            val result = createAccountUseCase(input)
            slowHintJob?.cancel()
            _uiState.update { state ->
                when (result) {
                    is AccountsResult.Success -> state.copy(
                        isSaving = false,
                        showSlowSaveHint = false,
                        saved = true,
                    )

                    is AccountsResult.Failure -> state.copy(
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

    override fun onCleared() {
        slowHintJob?.cancel()
        super.onCleared()
    }
}
