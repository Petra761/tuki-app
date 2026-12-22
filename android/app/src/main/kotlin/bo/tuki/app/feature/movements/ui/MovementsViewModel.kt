package bo.tuki.app.feature.movements.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import bo.tuki.app.feature.movements.domain.MonthOverview
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.MovementsRepository
import bo.tuki.app.feature.movements.domain.monthOverview
import bo.tuki.app.feature.movements.domain.todayInBolivia
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Filtro por cuenta, que llega al tocar una cuenta en la pestaña Cuentas.
data class AccountFilter(val id: String, val name: String)

data class MovementsUiState(
    val today: LocalDate,
    val month: YearMonth = YearMonth.from(today),
    val type: MovementType? = null,
    val account: AccountFilter? = null,
    // Nulo mientras carga.
    val overview: MonthOverview? = null,
    val loadFailed: Boolean = false,
) {
    val canGoForward: Boolean get() = month < YearMonth.from(today)
}

// La lista sale de la base local y se actualiza sola al registrar o sincronizar.
class MovementsViewModel(
    private val initialAccountId: String?,
    private val listAccounts: ListAccountsUseCase,
    private val repository: MovementsRepository,
    private val today: () -> LocalDate = ::todayInBolivia,
    private val coroutineScope: CoroutineScope? = null,
) : ViewModel() {
    private val scope: CoroutineScope
        get() = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(MovementsUiState(today = today()))
    val uiState: StateFlow<MovementsUiState> = _uiState.asStateFlow()
    private var observing: Job? = null

    init {
        load()
    }

    fun load() {
        observing?.cancel()
        _uiState.update { it.copy(loadFailed = false) }
        observing = scope.launch {
            // La primera vez descarga los datos; después responde con lo guardado.
            when (val accounts = listAccounts()) {
                is AccountsResult.Failure -> _uiState.update { it.copy(loadFailed = true) }

                is AccountsResult.Success -> {
                    val account = accounts.value.firstOrNull { it.id == initialAccountId }
                    _uiState.update { state ->
                        state.copy(account = account?.let { AccountFilter(it.id, it.name) })
                    }
                    observeMonth()
                }
            }
        }
    }

    // Si la app quedó abierta desde ayer, "Hoy" y el último mes disponible cambian.
    fun refreshToday() = _uiState.update { it.copy(today = today()) }

    fun onPreviousMonth() = _uiState.update { it.copy(month = it.month.minusMonths(1)) }

    fun onNextMonth() =
        _uiState.update { if (it.canGoForward) it.copy(month = it.month.plusMonths(1)) else it }

    fun onTypeSelected(type: MovementType?) = _uiState.update { it.copy(type = type) }

    fun onAccountFilterRemoved() = _uiState.update { it.copy(account = null) }

    private suspend fun observeMonth() {
        // Se trae también el mes anterior para comparar los gastos.
        val movements = _uiState.map { it.month to it.account?.id }
            .distinctUntilChanged()
            .flatMapLatest { (month, accountId) ->
                repository.observe(month.minusMonths(1).atDay(1), month.atEndOfMonth(), accountId)
                    .map { month to it }
            }
        val type = _uiState.map { it.type }.distinctUntilChanged()
        combine(movements, type) { (month, rows), selected ->
            month to monthOverview(rows, month, selected)
        }.collect { (month, overview) ->
            // Al cambiar de mes rápido, un resultado viejo no pisa al del mes en pantalla.
            _uiState.update { if (it.month == month) it.copy(overview = overview) else it }
        }
    }
}
