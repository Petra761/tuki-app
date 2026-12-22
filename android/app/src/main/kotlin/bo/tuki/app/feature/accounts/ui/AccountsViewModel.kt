package bo.tuki.app.feature.accounts.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.GetTotalBalanceUseCase
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Carga las cuentas y el balance total. Se vuelve a cargar cada vez que se muestra la
// pestaña, porque un movimiento o una cuenta nueva cambian los saldos.
class AccountsViewModel(
    private val listAccountsUseCase: ListAccountsUseCase,
    private val getTotalBalanceUseCase: GetTotalBalanceUseCase,
    private val coroutineScope: CoroutineScope? = null,
) : ViewModel() {
    private val scope: CoroutineScope
        get() = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(AccountsUiState())
    val uiState: StateFlow<AccountsUiState> = _uiState.asStateFlow()

    private var request: Job? = null

    init {
        load()
    }

    fun load() {
        if (request?.isActive == true) return
        // Con cuentas ya en pantalla se actualiza sin mostrar otra vez el esqueleto.
        _uiState.update { it.copy(isLoading = it.accounts.isEmpty(), error = null) }

        request = scope.launch {
            val accountsResult = listAccountsUseCase()
            val balanceResult = getTotalBalanceUseCase()
            val failure = listOf(accountsResult, balanceResult)
                .filterIsInstance<AccountsResult.Failure>()
                .firstOrNull()

            if (failure != null) {
                _uiState.update { it.copy(isLoading = false, error = failure.error) }
                return@launch
            }

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    error = null,
                    accounts = (accountsResult as AccountsResult.Success).value,
                    totalBalanceCents = (balanceResult as AccountsResult.Success).value,
                )
            }
        }
    }

    fun retry() = load()

    fun onToggleSection(kind: AccountKind) {
        _uiState.update { state ->
            val expanded = state.expandedKinds.toMutableSet()
            if (!expanded.add(kind)) expanded.remove(kind)
            state.copy(expandedKinds = expanded)
        }
    }
}
