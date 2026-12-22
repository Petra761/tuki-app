package bo.tuki.app.feature.movements.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiBottomSheet
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.movements.domain.MovementType

// Tipo de movimiento, vista de lista o calendario y, debajo, los filtros puestos. Al buscar
// no hay cambio de vista: los resultados siempre son una lista.
@Composable
internal fun MovementFilters(
    state: MovementsUiState,
    onTypeSelected: (MovementType?) -> Unit,
    onViewSelected: (MovementsView) -> Unit,
    onAccountRemoved: () -> Unit,
    onCategoryToggled: (CategoryFilter) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(TukiTheme.colors.background)
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val options = listOf(
                    null to R.string.movements_filter_all,
                    MovementType.EXPENSE to R.string.movements_filter_expense,
                    MovementType.INCOME to R.string.movements_filter_income,
                )
                options.forEach { (value, label) ->
                    MovementsChip(
                        text = stringResource(label),
                        selected = state.type == value,
                        onClick = { onTypeSelected(value) },
                    )
                }
            }
            if (!state.isSearching) ViewToggle(state.view, onViewSelected)
        }
        if (state.filterCount > 0) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                state.account?.let { account ->
                    RemovableChip(
                        name = account.name,
                        removeLabel = stringResource(
                            R.string.movements_remove_account_filter,
                            account.name,
                        ),
                        onRemove = onAccountRemoved,
                    )
                }
                state.categories.forEach { category ->
                    RemovableChip(
                        name = category.name,
                        removeLabel = stringResource(
                            R.string.movements_remove_category_filter,
                            category.name,
                        ),
                        onRemove = { onCategoryToggled(category) },
                    )
                }
            }
        }
    }
}

// Chip para elegir una opción o, con `isMultiple`, varias.
@Composable
internal fun MovementsChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isMultiple: Boolean = false,
    horizontalPadding: Dp = 12.dp,
) {
    val colors = TukiTheme.colors
    val action = if (isMultiple) {
        Modifier.toggleable(selected, enabled, Role.Checkbox) { onClick() }
    } else {
        Modifier.selectable(selected, enabled, Role.RadioButton, onClick = onClick)
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(TukiShapes.pill)
            .background(if (selected) colors.lime else colors.background)
            .border(1.dp, if (selected) colors.lime else colors.border, TukiShapes.pill)
            .then(action)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = when {
                selected -> colors.textOnLime
                enabled -> colors.textSecondary
                else -> colors.track
            },
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ViewToggle(view: MovementsView, onSelect: (MovementsView) -> Unit) {
    Row(
        modifier = Modifier
            .background(TukiTheme.colors.segmentTrack, TukiShapes.pill)
            .selectableGroup(),
    ) {
        ViewOption(
            icon = R.drawable.ic_list,
            description = stringResource(R.string.movements_view_list),
            selected = view == MovementsView.LIST,
            onClick = { onSelect(MovementsView.LIST) },
        )
        ViewOption(
            icon = R.drawable.ic_calendar,
            description = stringResource(R.string.movements_view_calendar),
            selected = view == MovementsView.CALENDAR,
            onClick = { onSelect(MovementsView.CALENDAR) },
        )
    }
}

@Composable
private fun ViewOption(
    @DrawableRes icon: Int,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = TukiTheme.colors
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(48.dp)
            .clip(TukiShapes.pill)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(3.dp)
            .background(
                if (selected) colors.segmentThumb else colors.segmentTrack,
                TukiShapes.pill,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = description,
            modifier = Modifier.size(20.dp),
            tint = if (selected) colors.text else colors.textSecondary,
        )
    }
}

@Composable
private fun RemovableChip(name: String, removeLabel: String, onRemove: () -> Unit) {
    val colors = TukiTheme.colors
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(TukiShapes.pill)
            .background(colors.lime)
            .clickable(role = Role.Button, onClickLabel = removeLabel, onClick = onRemove)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            color = colors.textOnLime,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = colors.textOnLime,
        )
    }
}

// Embudo: una cuenta y las categorías que hagan falta. Se aplica al tocar, así que cerrar la
// hoja no pierde lo elegido.
@Composable
internal fun FilterSheet(
    state: MovementsUiState,
    onAccountSelected: (AccountFilter?) -> Unit,
    onCategoryToggled: (CategoryFilter) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = TukiTheme.colors
    val options = state.filterOptions
    TukiBottomSheet(stringResource(R.string.movements_filter), onDismiss) { closeThen ->
        Column(
            modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterGroup(stringResource(R.string.movement_account), Modifier.selectableGroup()) {
                MovementsChip(
                    text = stringResource(R.string.movements_filter_all_accounts),
                    selected = state.account == null,
                    onClick = { onAccountSelected(null) },
                )
                options?.accounts?.forEach { account ->
                    MovementsChip(
                        text = account.name,
                        selected = account.id == state.account?.id,
                        onClick = { onAccountSelected(account) },
                    )
                }
            }
            val byType = options?.categories.orEmpty().groupBy { it.type }
            CategoryGroup(
                title = stringResource(R.string.movements_filter_expense_categories),
                categories = byType[MovementType.EXPENSE].orEmpty(),
                state = state,
                onToggled = onCategoryToggled,
            )
            CategoryGroup(
                title = stringResource(R.string.movements_filter_income_categories),
                categories = byType[MovementType.INCOME].orEmpty(),
                state = state,
                onToggled = onCategoryToggled,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.filterCount > 0) {
                TextButton(
                    onClick = onClear,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) { Text(stringResource(R.string.movements_filter_clear), color = colors.text) }
            }
            Button(
                onClick = { closeThen(onDismiss) },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                shape = TukiShapes.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.lime,
                    contentColor = colors.textOnLime,
                ),
            ) {
                Text(stringResource(R.string.movements_filter_done), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CategoryGroup(
    title: String,
    categories: List<Category>,
    state: MovementsUiState,
    onToggled: (CategoryFilter) -> Unit,
) {
    if (categories.isEmpty()) return
    FilterGroup(title) {
        categories.forEach { category ->
            MovementsChip(
                text = category.name,
                selected = category.id in state.categoryIds,
                onClick = { onToggled(CategoryFilter(category.id, category.name)) },
                isMultiple = true,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroup(
    title: String,
    modifier: Modifier = Modifier,
    chips: @Composable () -> Unit,
) {
    Text(
        text = title,
        modifier = Modifier.padding(top = 4.dp).semantics { heading() },
        style = MaterialTheme.typography.bodySmall,
        color = TukiTheme.colors.textSecondary,
    )
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) { chips() }
}
