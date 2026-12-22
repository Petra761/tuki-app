package bo.tuki.app.feature.movements.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.movements.domain.MovementDay
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.calendarWeeks
import java.time.LocalDate
import java.time.YearMonth

// Cuadrícula del mes desde el lunes. Cada día lleva un punto rojo si hubo gastos y uno verde
// si hubo ingresos; los días futuros no se pueden tocar.
@Composable
internal fun MonthCalendar(
    month: YearMonth,
    days: List<MovementDay>,
    selectedDay: LocalDate,
    today: LocalDate,
    onDaySelected: (LocalDate) -> Unit,
) {
    val weeks = remember(month) { calendarWeeks(month) }
    val byDate = remember(days) { days.associateBy { it.date } }
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        // Cada día ya se lee con su nombre: las iniciales solo sirven a la vista.
        Row(Modifier.clearAndSetSemantics {}) {
            stringArrayResource(R.array.movements_weekdays).forEach { initial ->
                Text(
                    text = initial,
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = TukiTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
        weeks.forEach { week ->
            Row {
                week.forEach { date ->
                    if (date == null) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        CalendarDay(
                            date = date,
                            day = byDate[date],
                            isSelected = date == selectedDay,
                            today = today,
                            onClick = { onDaySelected(date) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDay(
    date: LocalDate,
    day: MovementDay?,
    isSelected: Boolean,
    today: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val isFuture = date > today
    val hasExpenses = day?.movements.orEmpty().any { it.type == MovementType.EXPENSE }
    val hasIncome = day?.movements.orEmpty().any { it.type == MovementType.INCOME }
    val description = listOfNotNull(
        dayLabel(date, today),
        stringResource(R.string.movements_day_expenses).takeIf { hasExpenses },
        stringResource(R.string.movements_day_income).takeIf { hasIncome },
    ).joinToString(", ")
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .padding(1.dp)
            .clip(TukiShapes.tile)
            .background(if (isSelected) colors.lime else colors.background)
            .border(
                width = 1.dp,
                color = if (date == today) colors.text else Color.Transparent,
                shape = TukiShapes.tile,
            )
            .selectable(isSelected, enabled = !isFuture, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = when {
                isSelected -> colors.textOnLime
                isFuture -> colors.track
                else -> colors.text
            },
        )
        Row(Modifier.height(6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (hasExpenses) Dot(if (isSelected) colors.textOnLime else colors.expenseLarge)
            if (hasIncome) Dot(if (isSelected) colors.textOnLime else colors.income)
        }
    }
}

@Composable
private fun Dot(color: Color) = Box(Modifier.size(6.dp).background(color, TukiShapes.circle))
