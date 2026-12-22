package bo.tuki.app.feature.movements.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.BottomBarFollowsScroll
import bo.tuki.app.core.designsystem.SwipeAction
import bo.tuki.app.core.designsystem.TukiSwipeRow
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.designsystem.bottomBarHeight
import bo.tuki.app.feature.movements.domain.DeletedMovement
import bo.tuki.app.feature.movements.domain.MonthOverview
import bo.tuki.app.feature.movements.domain.Movement
import bo.tuki.app.feature.movements.domain.MovementDay
import java.time.LocalDate
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

// Ruta de la pestaña Movimientos. Desde Cuentas llega con una cuenta ya filtrada.
@Serializable
data class MovementsRoute(val accountId: String? = null)

private enum class MovementsSheet { NONE, MONTH, FILTERS }

// Movimientos de un mes, en lista o en calendario, con su resumen; o los de todos los meses
// al buscar. La cabecera y los filtros quedan fijos; el resumen se va con el desplazamiento
// para dar más espacio al contenido.
@Composable
fun MovementsScreen(
    modifier: Modifier = Modifier,
    accountId: String? = null,
    onOpenMovement: (String) -> Unit = {},
    onEditMovement: (Movement) -> Unit = {},
    onOpenSync: () -> Unit = {},
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    viewModel: MovementsViewModel = koinViewModel { parametersOf(accountId) },
) {
    val state by viewModel.uiState.collectAsState()
    var sheet by rememberSaveable { mutableStateOf(MovementsSheet.NONE) }
    // Cada lista guarda su posición: cerrar el buscador vuelve a donde estaba el mes.
    val monthList = rememberLazyListState()
    val searchList = rememberLazyListState()
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshToday()
        onPauseOrDispose {}
    }
    BackHandler(enabled = state.isSearching, onBack = viewModel::onSearchClosed)

    DeletedNotice(state.deleted, snackbar, viewModel)
    BottomBarFollowsScroll {
        val list = if (state.isSearching) searchList else monthList
        !state.loadFailed && state.overview != null && list.canScrollForward
    }
    val actions = rowActions(onOpenMovement, onEditMovement, viewModel)

    Column(modifier.fillMaxSize()) {
        val query = state.query
        if (query != null) {
            SearchBar(
                query = query,
                onQueryChanged = {
                    viewModel.onQueryChanged(it)
                    searchList.requestScrollToItem(0)
                },
                onClose = viewModel::onSearchClosed,
            )
        } else {
            MonthBar(
                state = state,
                onPrevious = viewModel::onPreviousMonth,
                onNext = viewModel::onNextMonth,
                onPickMonth = { sheet = MovementsSheet.MONTH },
                onSearch = viewModel::onSearchOpened,
                onFilter = {
                    viewModel.onFiltersOpened()
                    sheet = MovementsSheet.FILTERS
                },
                onOpenSync = onOpenSync,
            )
        }
        when {
            state.loadFailed -> MovementsError(onRetry = viewModel::load)
            state.overview == null -> MovementsSkeleton()
            else -> MovementsContent(state, viewModel, monthList, searchList, actions)
        }
    }

    when (sheet) {
        MovementsSheet.NONE -> Unit

        MovementsSheet.MONTH -> MonthSheet(
            month = state.month,
            today = state.today,
            onSelect = viewModel::onMonthSelected,
            onDismiss = { sheet = MovementsSheet.NONE },
        )

        MovementsSheet.FILTERS -> FilterSheet(
            state = state,
            onAccountSelected = viewModel::onAccountFilterSelected,
            onCategoryToggled = viewModel::onCategoryToggled,
            onClear = viewModel::onFiltersCleared,
            onDismiss = { sheet = MovementsSheet.NONE },
        )
    }
}

@Composable
private fun MovementsContent(
    state: MovementsUiState,
    viewModel: MovementsViewModel,
    monthList: LazyListState,
    searchList: LazyListState,
    actions: RowActions,
) {
    val overview = state.overview ?: return
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .monthSwipe(
                month = state.month,
                enabled = !state.isSearching,
                canGoForward = state.canGoForward,
                onPrevious = viewModel::onPreviousMonth,
                onNext = viewModel::onNextMonth,
            ),
        state = if (state.isSearching) searchList else monthList,
        // El botón `+` no debe tapar el último movimiento.
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = 96.dp + bottomBarHeight,
        ),
    ) {
        if (!state.isSearching) {
            item(key = "summary") { MonthSummaryCard(overview, state) }
        }
        stickyHeader(key = "filters") {
            MovementFilters(
                state = state,
                onTypeSelected = viewModel::onTypeSelected,
                onViewSelected = viewModel::onViewSelected,
                onAccountRemoved = { viewModel.onAccountFilterSelected(null) },
                onCategoryToggled = viewModel::onCategoryToggled,
            )
        }
        when {
            state.isSearching -> if (state.results.isEmpty()) {
                item(key = "search-message") { SearchMessage(state.query.orEmpty()) }
            } else {
                dayList(state.results, state.today, actions)
            }

            !overview.hasMovements -> item(key = "empty") {
                if (state.categories.isEmpty()) EmptyMonth() else EmptyFilter()
            }

            state.view == MovementsView.CALENDAR -> calendarContent(
                state = state,
                overview = overview,
                onDaySelected = viewModel::onDaySelected,
                actions = actions,
            )

            overview.days.isEmpty() -> item(key = "empty-filter") { EmptyFilter() }

            else -> dayList(overview.days, state.today, actions)
        }
    }
}

private fun LazyListScope.dayList(days: List<MovementDay>, today: LocalDate, actions: RowActions) =
    days.forEach { day ->
        item(key = "day-${day.date}") { DayHeader(day, today, Modifier.animateItem()) }
        movementRows(day, actions)
    }

private fun LazyListScope.movementRows(day: MovementDay, actions: RowActions) =
    items(day.movements, key = { it.id }) { movement ->
        Column(Modifier.animateItem()) {
            HorizontalDivider(thickness = 0.5.dp, color = TukiTheme.colors.border)
            SwipeableMovement(movement, actions)
        }
    }

// Lo que se puede hacer con una fila: tocarla, deslizarla a la derecha o a la izquierda.
private class RowActions(
    val onOpen: (String) -> Unit,
    val onEdit: (Movement) -> Unit,
    val onDelete: suspend (Movement) -> Boolean,
)

@Composable
private fun rowActions(
    onOpen: (String) -> Unit,
    onEdit: (Movement) -> Unit,
    viewModel: MovementsViewModel,
): RowActions {
    val currentOpen by rememberUpdatedState(onOpen)
    val currentEdit by rememberUpdatedState(onEdit)
    return remember(viewModel) {
        RowActions(
            onOpen = { currentOpen(it) },
            onEdit = { currentEdit(it) },
            onDelete = { viewModel.onDelete(it.id).await() },
        )
    }
}

@Composable
private fun SwipeableMovement(movement: Movement, actions: RowActions) {
    val colors = TukiTheme.colors
    TukiSwipeRow(
        start = SwipeAction(
            label = stringResource(R.string.movement_edit),
            icon = R.drawable.ic_pencil,
            background = colors.lime,
            content = colors.textOnLime,
            onSwipe = {
                actions.onEdit(movement)
                false
            },
        ),
        end = SwipeAction(
            label = stringResource(R.string.movement_delete_confirm),
            icon = R.drawable.ic_trash,
            background = colors.expenseLarge,
            content = colors.background,
            onSwipe = { actions.onDelete(movement) },
        ),
    ) {
        MovementRow(movement, onClick = { actions.onOpen(movement.id) })
    }
}

// "Movimiento eliminado" con "Deshacer". Si la pantalla se cierra, el aviso se va con ella.
@Composable
private fun DeletedNotice(
    deleted: DeletedMovement?,
    snackbar: SnackbarHostState,
    viewModel: MovementsViewModel,
) {
    val message = stringResource(R.string.movement_deleted)
    val undo = stringResource(R.string.movement_undo)
    LaunchedEffect(deleted) {
        if (deleted == null) return@LaunchedEffect
        try {
            val result = snackbar.showSnackbar(message, undo, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) viewModel.onUndoDelete(deleted)
        } finally {
            viewModel.onDeleteNoticeGone(deleted)
        }
    }
}

// La cuadrícula y, debajo, los movimientos del día elegido.
private fun LazyListScope.calendarContent(
    state: MovementsUiState,
    overview: MonthOverview,
    onDaySelected: (LocalDate) -> Unit,
    actions: RowActions,
) {
    val selected = overview.days.firstOrNull { it.date == state.selectedDay }
        ?: MovementDay(state.selectedDay, emptyList())
    item(key = "calendar") {
        MonthCalendar(
            month = state.month,
            days = overview.days,
            selectedDay = state.selectedDay,
            today = state.today,
            onDaySelected = onDaySelected,
        )
    }
    item(key = "selected-day") { DayHeader(selected, state.today) }
    if (selected.movements.isEmpty()) {
        item(key = "empty-day") {
            Text(
                text = stringResource(R.string.movements_empty_day),
                modifier = Modifier.padding(vertical = 12.dp),
                color = TukiTheme.colors.textSecondary,
            )
        }
    } else {
        movementRows(selected, actions)
    }
}

@Composable
private fun DayHeader(day: MovementDay, today: LocalDate, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(TukiTheme.colors.background)
            .padding(top = 12.dp, bottom = 6.dp)
            .semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = dayLabel(day.date, today),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
        )
        if (day.movements.isNotEmpty()) {
            Text(
                text = moneyText(day.netCents, withPlus = true),
                style = MaterialTheme.typography.bodySmall,
                color = TukiTheme.colors.textSecondary,
            )
        }
    }
}
