package bo.tuki.app.feature.movements.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.offline.SyncStatusPill
import bo.tuki.app.feature.movements.domain.MonthOverview
import bo.tuki.app.feature.movements.domain.MovementDay
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

// Ruta de la pestaña Movimientos. Desde Cuentas llega con una cuenta ya filtrada.
@Serializable
data class MovementsRoute(val accountId: String? = null)

// Movimientos de un mes, con su resumen. El mes y los filtros quedan fijos; el resumen se
// va con el desplazamiento para dar más espacio a la lista.
@Composable
fun MovementsScreen(
    modifier: Modifier = Modifier,
    accountId: String? = null,
    onOpenMovement: (String) -> Unit = {},
    onOpenSync: () -> Unit = {},
    viewModel: MovementsViewModel = koinViewModel { parametersOf(accountId) },
) {
    val state by viewModel.uiState.collectAsState()
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshToday()
        onPauseOrDispose {}
    }

    Column(modifier.fillMaxSize()) {
        MonthBar(
            month = state.month,
            canGoForward = state.canGoForward,
            onPrevious = viewModel::onPreviousMonth,
            onNext = viewModel::onNextMonth,
            onOpenSync = onOpenSync,
        )
        val overview = state.overview
        when {
            state.loadFailed -> MovementsError(onRetry = viewModel::load)

            overview == null -> MovementsSkeleton()

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // El botón `+` no debe tapar el último movimiento.
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            ) {
                item(key = "summary") { MonthSummaryCard(overview, state.month, state.account) }
                stickyHeader(key = "filters") {
                    MovementFilters(
                        type = state.type,
                        account = state.account,
                        onTypeSelected = viewModel::onTypeSelected,
                        onAccountRemoved = viewModel::onAccountFilterRemoved,
                    )
                }
                monthContent(overview, state.today, onOpenMovement)
            }
        }
    }
}

private fun LazyListScope.monthContent(
    overview: MonthOverview,
    today: LocalDate,
    onOpenMovement: (String) -> Unit,
) {
    when {
        !overview.hasMovements -> item(key = "empty") { EmptyMonth() }

        overview.days.isEmpty() -> item(key = "empty-filter") { EmptyFilter() }

        else -> overview.days.forEach { day ->
            item(key = "day-${day.date}") { DayHeader(day, today) }
            items(day.movements, key = { it.id }) { movement ->
                HorizontalDivider(thickness = 0.5.dp, color = TukiTheme.colors.border)
                MovementRow(movement, onClick = { onOpenMovement(movement.id) })
            }
        }
    }
}

@Composable
private fun MonthBar(
    month: YearMonth,
    canGoForward: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenSync: () -> Unit,
) {
    val colors = TukiTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 8.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_left),
                    contentDescription = stringResource(R.string.movements_previous_month),
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = monthLabel(month),
                modifier = Modifier.weight(1f, fill = false).semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IconButton(onClick = onNext, enabled = canGoForward) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = stringResource(R.string.movements_next_month),
                    modifier = Modifier.size(20.dp),
                    tint = if (canGoForward) colors.text else colors.track,
                )
            }
        }
        SyncStatusPill(onClick = onOpenSync)
    }
}

@Composable
private fun DayHeader(day: MovementDay, today: LocalDate) {
    Row(
        modifier = Modifier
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
        Text(
            text = moneyText(day.netCents, withPlus = true),
            style = MaterialTheme.typography.bodySmall,
            color = TukiTheme.colors.textSecondary,
        )
    }
}
