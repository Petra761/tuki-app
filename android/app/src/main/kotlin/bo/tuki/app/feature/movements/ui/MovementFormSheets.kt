package bo.tuki.app.feature.movements.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiBottomSheet
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.ui.sectionIcon
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private const val QUICK_DAYS = 4L

@Composable
internal fun AccountSheet(
    state: MovementFormUiState,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    TukiBottomSheet(stringResource(R.string.movement_account), onDismiss) { closeThen ->
        if (state.accounts.isEmpty()) {
            Text(
                text = stringResource(R.string.movement_no_accounts),
                color = TukiTheme.colors.textSecondary,
            )
        }
        Column(Modifier.selectableGroup().verticalScroll(rememberScrollState())) {
            state.accounts.forEach { account ->
                OptionRow(
                    text = account.name,
                    icon = sectionIcon(account.kind),
                    selected = account.id == state.accountId,
                    detail = moneyText(account.balanceCents),
                    onClick = {
                        closeThen {
                            onSelect(account.id)
                            onDismiss()
                        }
                    },
                )
            }
        }
    }
}

// Hoy y los tres días anteriores a un toque; el resto, en el calendario de Material.
@Composable
internal fun DateSheet(
    state: MovementFormUiState,
    onSelect: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    var pickOther by rememberSaveable { mutableStateOf(false) }
    if (pickOther) {
        OtherDateDialog(state, onSelect, onDismiss)
        return
    }
    val quickDays = (0 until QUICK_DAYS).map { state.today.minusDays(it) }
    TukiBottomSheet(stringResource(R.string.movement_date), onDismiss) { closeThen ->
        Column(Modifier.selectableGroup()) {
            quickDays.forEach { day ->
                OptionRow(
                    text = dayLabel(day, state.today),
                    icon = R.drawable.ic_calendar,
                    selected = day == state.date,
                    onClick = {
                        closeThen {
                            onSelect(day)
                            onDismiss()
                        }
                    },
                )
            }
            OptionRow(
                text = stringResource(R.string.movement_other_date),
                icon = R.drawable.ic_calendar,
                selected = state.date !in quickDays,
                detail = if (state.date in quickDays) null else shortDate(state.date, state.today),
                onClick = { closeThen { pickOther = true } },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OtherDateDialog(
    state: MovementFormUiState,
    onSelect: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    // El calendario de Material trabaja con la medianoche UTC de cada día.
    val picker = rememberDatePickerState(
        initialSelectedDateMillis = state.date.atStartOfDay(ZoneOffset.UTC).toInstant()
            .toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) =
                utcDate(utcTimeMillis) <= state.today

            override fun isSelectableYear(year: Int) = year <= state.today.year
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = picker.selectedDateMillis != null,
                onClick = {
                    picker.selectedDateMillis?.let { onSelect(utcDate(it)) }
                    onDismiss()
                },
            ) { Text(stringResource(R.string.movement_use_date), color = TukiTheme.colors.text) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = TukiTheme.colors.textSecondary)
            }
        },
    ) { DatePicker(picker) }
}

private fun utcDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()

@Composable
private fun OptionRow(
    text: String,
    @DrawableRes icon: Int,
    selected: Boolean,
    onClick: () -> Unit,
    detail: String? = null,
) {
    val colors = TukiTheme.colors
    HorizontalDivider(thickness = 0.5.dp, color = colors.border)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .selectable(selected, role = Role.RadioButton, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(20.dp), tint = colors.text)
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
        if (detail != null) {
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        if (selected) Icon(painterResource(R.drawable.ic_check), null, Modifier.size(18.dp))
    }
}
