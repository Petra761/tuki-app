package bo.tuki.app.feature.accounts.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.GetTotalBalanceUseCase
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Carga la lista y el balance total por separado: el balance lo calcula el backend.
class AccountsViewModel(
    private val listAccountsUseCase: ListAccountsUseCase,
    private val getTotalBalanceUseCase: GetTotalBalanceUseCase,
    private val coroutineScope: CoroutineScope? = null,
) : ViewModel() {
    private val scope: CoroutineScope
        get() = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(AccountsUiState())
    val uiState: StateFlow<AccountsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }

        scope.launch {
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
