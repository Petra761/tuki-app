package bo.tuki.app.feature.movements.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.ui.AutoFitAmount
import bo.tuki.app.feature.accounts.ui.sectionIcon
import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.categories.ui.IconTile
import bo.tuki.app.feature.movements.domain.AmountInput
import bo.tuki.app.feature.movements.domain.MovementType

private const val CATEGORY_COLUMNS = 4

@Composable
internal fun MovementTypeSelector(
    selected: MovementType,
    onSelect: (MovementType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val label = stringResource(R.string.movement_type_label)
    Row(
        modifier
            .background(colors.segmentTrack, TukiShapes.pill)
            .padding(3.dp)
            .selectableGroup()
            .semantics { contentDescription = label },
    ) {
        MovementType.entries.forEach { type ->
            val active = type == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(TukiShapes.pill)
                    .background(if (active) colors.segmentThumb else colors.segmentTrack)
                    .selectable(active, role = Role.RadioButton) { onSelect(type) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(
                        when (type) {
                            MovementType.EXPENSE -> R.string.movement_expense
                            MovementType.INCOME -> R.string.movement_income
                        },
                    ),
                    color = if (active) colors.text else colors.textSecondary,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}

// Monto grande con signo y color, y cómo quedará el saldo de la cuenta.
@Composable
internal fun AmountHeader(state: MovementFormUiState, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    val effect = state.balanceEffectCents
    val sign = when {
        effect < 0 -> "− "
        effect > 0 -> "+ "
        else -> ""
    }
    val text = "$sign${stringResource(R.string.currency_symbol)} ${state.amount.formatted}"
    val description = stringResource(R.string.movement_amount_cd, text)
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        AutoFitAmount(
            text = text,
            style = MaterialTheme.typography.displayLarge,
            color = when {
                effect < 0 -> colors.expenseLarge
                effect > 0 -> colors.income
                else -> colors.textSecondary
            },
            modifier = Modifier
                .padding(top = 14.dp)
                .clearAndSetSemantics { contentDescription = description },
            minFontSizeSp = 20f,
            textAlign = TextAlign.Center,
        )
        val account = state.account
        val balance = state.balanceAfterCents
        Text(
            text = if (effect == 0L || account == null || balance == null) {
                stringResource(R.string.movement_amount_hint)
            } else {
                stringResource(R.string.movement_balance_after, account.name, moneyText(balance))
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun AccountAndDateChips(
    state: MovementFormUiState,
    onAccount: () -> Unit,
    onDate: () -> Unit,
) {
    Row(
        modifier = Modifier.padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val account = state.account
        val name = account?.name ?: stringResource(R.string.movement_choose_account)
        val date = dayLabel(state.date, state.today)
        FormChip(
            text = name,
            icon = account?.let { sectionIcon(it.kind) } ?: R.drawable.ic_wallet,
            description = stringResource(R.string.movement_account_cd, name),
            onClick = onAccount,
            modifier = Modifier.weight(1f, fill = false),
            showChevron = true,
        )
        FormChip(
            text = date,
            icon = R.drawable.ic_calendar,
            description = stringResource(R.string.movement_date_cd, date),
            onClick = onDate,
        )
    }
}

@Composable
private fun FormChip(
    text: String,
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showChevron: Boolean = false,
) {
    val colors = TukiTheme.colors
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(TukiShapes.pill)
            .background(colors.surface)
            .border(1.dp, colors.border, TukiShapes.pill)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(18.dp), tint = colors.text)
        Text(
            text = text,
            modifier = Modifier.weight(1f, fill = false).clearAndSetSemantics {},
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
        )
        if (showChevron) {
            Icon(painterResource(R.drawable.ic_chevron_down), null, Modifier.size(16.dp))
        }
    }
}

// Cuadrícula de cuatro columnas. Son pocas y van dentro de una pantalla que ya se
// desplaza, por eso no usa una cuadrícula perezosa.
@Composable
internal fun CategoryGrid(state: MovementFormUiState, onSelect: (String) -> Unit) {
    if (state.categories.isEmpty()) {
        Text(
            text = stringResource(R.string.movement_no_categories),
            modifier = Modifier.padding(vertical = 20.dp),
            color = TukiTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        return
    }
    Column(
        modifier = Modifier.padding(top = 14.dp).selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.categories.chunked(CATEGORY_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { category ->
                    CategoryOption(
                        category = category,
                        selected = category.id == state.categoryId,
                        onSelect = { onSelect(category.id) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(CATEGORY_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun CategoryOption(
    category: Category,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    Column(
        modifier = modifier
            .clip(TukiShapes.tile)
            .selectable(selected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        // El nombre ya describe la opción; el ícono no se lee aparte.
        Box(Modifier.clearAndSetSemantics {}) { IconTile(category.icon, selected) }
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) colors.text else colors.textSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// Nota en una línea simple y, a su lado, el botón que invierte el signo.
@Composable
internal fun NoteRow(
    state: MovementFormUiState,
    onNoteChanged: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    onRefund: () -> Unit,
) {
    val colors = TukiTheme.colors
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    val hint = stringResource(R.string.movement_note)
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            BasicTextField(
                value = state.note,
                onValueChange = onNoteChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .onFocusChanged {
                        focused = it.isFocused
                        onFocusChanged(it.isFocused)
                    }
                    .semantics { contentDescription = hint },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.text),
                singleLine = true,
                cursorBrush = SolidColor(colors.income),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                decorationBox = { field ->
                    Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) {
                        if (state.note.isEmpty()) {
                            Text(
                                text = hint,
                                modifier = Modifier.clearAndSetSemantics {},
                                color = colors.textSecondary,
                            )
                        }
                        field()
                    }
                },
            )
            HorizontalDivider(
                thickness = if (focused) 3.dp else 1.5.dp,
                color = if (focused) colors.income else colors.textSecondary,
            )
        }
        RefundChip(state, onRefund)
    }
}

@Composable
private fun RefundChip(state: MovementFormUiState, onToggle: () -> Unit) {
    val colors = TukiTheme.colors
    val active = state.isRefund
    val content = if (active) colors.textOnLime else colors.text
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(TukiShapes.pill)
            .background(if (active) colors.lime else colors.surface)
            .border(1.dp, if (active) colors.lime else colors.border, TukiShapes.pill)
            .toggleable(active, role = Role.Checkbox) { onToggle() }
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(
                if (active) R.drawable.ic_check else R.drawable.ic_arrow_back_up,
            ),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = content,
        )
        Text(
            text = stringResource(
                when (state.type) {
                    MovementType.EXPENSE -> R.string.movement_refund_expense
                    MovementType.INCOME -> R.string.movement_refund_income
                },
            ),
            color = content,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
internal fun AmountKeypad(onChange: ((AmountInput) -> AmountInput) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        listOf(1..3, 4..6, 7..9).forEach { digits ->
            Row {
                digits.forEach { digit ->
                    Key(onClick = { onChange { it.digit(digit) } }) { KeyText(digit.toString()) }
                }
            }
        }
        Row {
            val comma = stringResource(R.string.movement_key_comma)
            Key(onClick = { onChange { it.comma() } }) {
                KeyText(",", Modifier.clearAndSetSemantics { contentDescription = comma })
            }
            Key(onClick = { onChange { it.digit(0) } }) { KeyText("0") }
            Key(onClick = { onChange { it.delete() } }) {
                Icon(
                    painter = painterResource(R.drawable.ic_backspace),
                    contentDescription = stringResource(R.string.movement_key_delete),
                )
            }
        }
    }
}

@Composable
private fun RowScope.Key(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(TukiShapes.tile)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun KeyText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Medium,
    )
}
