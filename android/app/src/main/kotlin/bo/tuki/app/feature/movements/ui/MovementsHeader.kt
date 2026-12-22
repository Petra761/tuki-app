package bo.tuki.app.feature.movements.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiBottomSheet
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.offline.SyncStatusPill
import java.time.LocalDate
import java.time.YearMonth

// Por debajo de este ancho, "Diciembre 2026" no entra junto a los demás botones.
private val FULL_MONTH_MIN_WIDTH = 400.dp

// Y por debajo de este, la luz de sincronización deja su lugar al mes; sigue en las demás
// pestañas.
private val SYNC_LIGHT_MIN_WIDTH = 340.dp
private const val MONTHS_PER_ROW = 3
private const val MONTHS_IN_YEAR = 12

// Mes a la izquierda; estado de sincronización, buscar y filtrar a la derecha.
@Composable
internal fun MonthBar(
    state: MovementsUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPickMonth: () -> Unit,
    onSearch: () -> Unit,
    onFilter: () -> Unit,
    onOpenSync: () -> Unit,
) {
    val colors = TukiTheme.colors
    BoxWithConstraints(Modifier.fillMaxWidth().padding(start = 4.dp, top = 8.dp, end = 4.dp)) {
        val isWide = maxWidth >= FULL_MONTH_MIN_WIDTH
        val showsSync = maxWidth >= SYNC_LIGHT_MIN_WIDTH
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                StepButton(
                    icon = R.drawable.ic_chevron_left,
                    description = stringResource(R.string.movements_previous_month),
                    onClick = onPrevious,
                )
                MonthName(
                    month = state.month,
                    isWide = isWide,
                    onClick = onPickMonth,
                    modifier = Modifier.weight(1f, fill = false),
                )
                StepButton(
                    icon = R.drawable.ic_chevron_right,
                    description = stringResource(R.string.movements_next_month),
                    onClick = onNext,
                    enabled = state.canGoForward,
                )
            }
            if (showsSync) SyncStatusPill(onClick = onOpenSync, showLabel = false)
            IconButton(onClick = onSearch) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = stringResource(R.string.movements_search),
                    modifier = Modifier.size(22.dp),
                )
            }
            val isFiltered = state.filterCount > 0
            IconButton(onClick = onFilter) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (isFiltered) colors.lime else colors.background,
                            TukiShapes.circle,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_filter),
                        contentDescription = if (isFiltered) {
                            stringResource(R.string.movements_filter_active, state.filterCount)
                        } else {
                            stringResource(R.string.movements_filter)
                        },
                        modifier = Modifier.size(22.dp),
                        tint = if (isFiltered) colors.textOnLime else colors.text,
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthName(
    month: YearMonth,
    isWide: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val full = monthLabel(month)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(TukiShapes.pill)
            .clickable(
                onClickLabel = stringResource(R.string.movements_pick_month),
                role = Role.Button,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) { heading() }
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (isWide) full else compactMonthLabel(month),
            modifier = Modifier.weight(1f, fill = false).semantics { contentDescription = full },
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            painter = painterResource(R.drawable.ic_chevron_down),
            contentDescription = null,
            modifier = Modifier.padding(start = 2.dp).size(16.dp),
            tint = TukiTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun StepButton(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val colors = TukiTheme.colors
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(
            painter = painterResource(icon),
            contentDescription = description,
            modifier = Modifier.size(20.dp),
            tint = if (enabled) colors.text else colors.track,
        )
    }
}

// Reemplaza a la cabecera mientras se busca. Busca en todos los meses.
@Composable
internal fun SearchBar(query: String, onQueryChanged: (String) -> Unit, onClose: () -> Unit) {
    val colors = TukiTheme.colors
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    // Solo al abrir: al volver de un detalle no debe saltar el teclado otra vez.
    var hasFocusedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!hasFocusedOnce) {
            hasFocusedOnce = true
            focusRequester.requestFocus()
        }
    }
    val hint = stringResource(R.string.movements_search_hint)

    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = stringResource(R.string.movements_search_close),
            )
        }
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            BasicTextField(
                value = query,
                onValueChange = onQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .semantics { contentDescription = hint },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
                singleLine = true,
                cursorBrush = SolidColor(colors.income),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                decorationBox = { field ->
                    Box(Modifier.heightIn(min = 46.dp), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = hint,
                                modifier = Modifier.clearAndSetSemantics {},
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        field()
                    }
                },
            )
            HorizontalDivider(thickness = 1.5.dp, color = colors.textSecondary)
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChanged("") }) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.movements_search_clear),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

// Los doce meses de un año, para saltar lejos sin usar las flechas.
@Composable
internal fun MonthSheet(
    month: YearMonth,
    today: LocalDate,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit,
) {
    var year by rememberSaveable { mutableIntStateOf(month.year) }
    TukiBottomSheet(stringResource(R.string.movements_pick_month), onDismiss) { closeThen ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StepButton(
                icon = R.drawable.ic_chevron_left,
                description = stringResource(R.string.movements_previous_year),
                onClick = { year-- },
            )
            Text(
                text = year.toString(),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            StepButton(
                icon = R.drawable.ic_chevron_right,
                description = stringResource(R.string.movements_next_year),
                onClick = { year++ },
                enabled = year < today.year,
            )
        }
        Column(
            modifier = Modifier.padding(top = 8.dp).selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (1..MONTHS_IN_YEAR).chunked(MONTHS_PER_ROW).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { number ->
                        val option = YearMonth.of(year, number)
                        MovementsChip(
                            text = monthName(option),
                            selected = option == month,
                            onClick = {
                                closeThen {
                                    onSelect(option)
                                    onDismiss()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = option <= YearMonth.from(today),
                            horizontalPadding = 4.dp,
                        )
                    }
                }
            }
        }
    }
}
