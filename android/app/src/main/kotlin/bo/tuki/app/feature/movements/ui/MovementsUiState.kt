package bo.tuki.app.feature.movements.ui

import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.movements.domain.DeletedMovement
import bo.tuki.app.feature.movements.domain.MonthOverview
import bo.tuki.app.feature.movements.domain.MovementDay
import bo.tuki.app.feature.movements.domain.MovementType
import java.time.LocalDate
import java.time.YearMonth

enum class MovementsView { LIST, CALENDAR }

// Filtro por cuenta: se elige en el embudo o llega al tocar una cuenta en Cuentas.
data class AccountFilter(val id: String, val name: String)

data class CategoryFilter(val id: String, val name: String)

// Lo que se puede elegir en la hoja de filtros.
data class FilterOptions(val accounts: List<AccountFilter>, val categories: List<Category>)

data class MovementsUiState(
    val today: LocalDate,
    val month: YearMonth = YearMonth.from(today),
    val view: MovementsView = MovementsView.LIST,
    // Día tocado en el calendario; nulo hasta que se elige uno en el mes.
    val pickedDay: LocalDate? = null,
    val type: MovementType? = null,
    val account: AccountFilter? = null,
    val categories: List<CategoryFilter> = emptyList(),
    val filterOptions: FilterOptions? = null,
    // Nulo mientras carga.
    val overview: MonthOverview? = null,
    // Nulo cuando el buscador está cerrado.
    val query: String? = null,
    val results: List<MovementDay> = emptyList(),
    val loadFailed: Boolean = false,
    // El último eliminado al deslizar, mientras se puede deshacer.
    val deleted: DeletedMovement? = null,
) {
    val canGoForward: Boolean get() = month < YearMonth.from(today)
    val isSearching: Boolean get() = query != null
    val categoryIds: Set<String> get() = categories.map { it.id }.toSet()
    val filterCount: Int get() = categories.size + if (account == null) 0 else 1

    // Sin elegir, el calendario abre en hoy o en el último día de un mes pasado.
    val selectedDay: LocalDate
        get() = pickedDay?.takeIf { YearMonth.from(it) == month }
            ?: minOf(month.atEndOfMonth(), today)
}
