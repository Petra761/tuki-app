package bo.tuki.app.feature.movements.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.categories.domain.ManageCategories
import bo.tuki.app.feature.movements.domain.DeletedMovement
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.MovementsRepository
import bo.tuki.app.feature.movements.domain.monthOverview
import bo.tuki.app.feature.movements.domain.searchMovements
import bo.tuki.app.feature.movements.domain.todayInBolivia
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// "Desde siempre" para el buscador: anterior a cualquier movimiento real.
private val FIRST_DAY: LocalDate = LocalDate.of(1900, 1, 1)

// La lista sale de la base local y se actualiza sola al registrar o sincronizar.
class MovementsViewModel(
    private val initialAccountId: String?,
    private val listAccounts: ListAccountsUseCase,
    private val manageCategories: ManageCategories,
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
                    launch { observeSearch() }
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

    fun onMonthSelected(month: YearMonth) =
        _uiState.update { if (month <= YearMonth.from(it.today)) it.copy(month = month) else it }

    fun onViewSelected(view: MovementsView) = _uiState.update { it.copy(view = view) }

    fun onDaySelected(day: LocalDate) =
        _uiState.update { if (day <= it.today) it.copy(pickedDay = day) else it }

    fun onSearchOpened() = _uiState.update { it.copy(query = "") }

    fun onQueryChanged(query: String) = _uiState.update { it.copy(query = query) }

    fun onSearchClosed() = _uiState.update { it.copy(query = null, results = emptyList()) }

    // Se piden al abrir la hoja porque pueden haber cambiado en Cuentas o en Más.
    fun onFiltersOpened() {
        scope.launch {
            val accounts = (listAccounts() as? AccountsResult.Success)?.value.orEmpty()
            val options = FilterOptions(
                accounts = accounts.map { AccountFilter(it.id, it.name) },
                categories = loadCategories(),
            )
            _uiState.update { it.copy(filterOptions = options) }
        }
    }

    fun onAccountFilterSelected(account: AccountFilter?) =
        _uiState.update { it.copy(account = account) }

    fun onCategoryToggled(category: CategoryFilter) = _uiState.update { state ->
        val others = state.categories.filter { it.id != category.id }
        val isNew = others.size == state.categories.size
        state.copy(categories = if (isNew) others + category else others)
    }

    fun onFiltersCleared() = _uiState.update { it.copy(account = null, categories = emptyList()) }

    fun onTypeSelected(type: MovementType?) = _uiState.update { it.copy(type = type) }

    // Falso si no se pudo eliminar. Corre aquí y no en la fila, que desaparece al eliminarse.
    fun onDelete(id: String): Deferred<Boolean> = scope.async {
        try {
            val deleted = repository.delete(id)
            _uiState.update { it.copy(deleted = deleted) }
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
    }

    fun onUndoDelete(deleted: DeletedMovement) {
        onDeleteNoticeGone(deleted)
        scope.launch {
            try {
                repository.undoDelete(deleted)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Se vuelve a ofrecer: así no se pierde el movimiento.
                _uiState.update { it.copy(deleted = deleted) }
            }
        }
    }

    fun onDeleteNoticeGone(deleted: DeletedMovement) =
        _uiState.update { if (it.deleted == deleted) it.copy(deleted = null) else it }

    private suspend fun observeMonth() {
        // Se trae también el mes anterior para comparar los gastos.
        val movements = _uiState.map { it.month to it.account?.id }
            .distinctUntilChanged()
            .flatMapLatest { (month, accountId) ->
                repository.observe(month.minusMonths(1).atDay(1), month.atEndOfMonth(), accountId)
                    .map { month to it }
            }
        val filters = _uiState.map { it.type to it.categoryIds }.distinctUntilChanged()
        combine(movements, filters) { (month, rows), (type, categoryIds) ->
            month to monthOverview(rows, month, type, categoryIds)
        }.collect { (month, overview) ->
            // Al cambiar de mes rápido, un resultado viejo no pisa al del mes en pantalla.
            _uiState.update { if (it.month == month) it.copy(overview = overview) else it }
        }
    }

    // Busca en todos los meses y solo mientras el buscador está abierto.
    private suspend fun observeSearch() {
        val movements = _uiState.map { it.isSearching to it.account?.id }
            .distinctUntilChanged()
            .flatMapLatest { (isSearching, accountId) ->
                if (isSearching) {
                    repository.observe(FIRST_DAY, today(), accountId)
                } else {
                    flowOf(emptyList())
                }
            }
        val search = _uiState.map { Triple(it.query.orEmpty(), it.type, it.categoryIds) }
            .distinctUntilChanged()
        combine(movements, search) { rows, (query, type, categoryIds) ->
            searchMovements(rows, query, type, categoryIds)
        }.collect { results -> _uiState.update { it.copy(results = results) } }
    }

    private suspend fun loadCategories(): List<Category> = try {
        manageCategories.list()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        emptyList()
    }
}
