package bo.tuki.app.feature.movements.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.ui.AutoFitAmount
import bo.tuki.app.feature.movements.domain.MonthOverview
import bo.tuki.app.feature.movements.domain.MovementType
import java.time.YearMonth
import kotlin.math.abs

@Composable
internal fun MonthSummaryCard(overview: MonthOverview, month: YearMonth, account: AccountFilter?) {
    val colors = TukiTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .background(colors.highlight, TukiShapes.highlightCard)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (account == null) {
                    stringResource(R.string.movements_balance)
                } else {
                    stringResource(R.string.movements_balance_of, account.name)
                },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryOnHighlight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            overview.expenseChangePercent?.let { ExpenseChange(it, month.minusMonths(1)) }
        }
        AutoFitAmount(
            text = moneyText(overview.netCents, withPlus = true),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = if (overview.netCents <
                0
            ) {
                colors.expenseOnHighlight
            } else {
                colors.textOnHighlight
            },
        )
        Row {
            val income = moneyText(overview.incomeCents, withPlus = true)
            val expense = moneyText(-overview.expenseCents, withPlus = true)
            val incomeLabel = stringResource(R.string.movements_income_cd, income)
            val expenseLabel = stringResource(R.string.movements_expense_cd, expense)
            AutoFitAmount(
                text = income,
                style = MaterialTheme.typography.labelLarge,
                color = colors.income,
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics { contentDescription = incomeLabel },
            )
            AutoFitAmount(
                text = expense,
                style = MaterialTheme.typography.labelLarge,
                // Con más reembolsos que gastos, el total suma en vez de restar.
                color = if (overview.expenseCents < 0) colors.income else colors.expenseOnHighlight,
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics { contentDescription = expenseLabel },
            )
        }
    }
}

// "Gastos −8 % vs nov". La flecha acompaña al signo.
@Composable
private fun ExpenseChange(percent: Int, previousMonth: YearMonth) {
    val colors = TukiTheme.colors
    val sign = when {
        percent > 0 -> "+"
        percent < 0 -> "−"
        else -> ""
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(
                if (percent > 0) R.drawable.ic_trending_up else R.drawable.ic_trending_down,
            ),
            contentDescription = null,
            modifier = Modifier.padding(end = 4.dp).size(14.dp),
            tint = colors.secondaryOnHighlight,
        )
        Text(
            text = stringResource(
                R.string.movements_expense_change,
                "$sign${abs(percent)}",
                shortMonthLabel(previousMonth),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = colors.secondaryOnHighlight,
        )
    }
}

@Composable
internal fun MovementFilters(
    type: MovementType?,
    account: AccountFilter?,
    onTypeSelected: (MovementType?) -> Unit,
    onAccountRemoved: () -> Unit,
) {
    val colors = TukiTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val options = listOf(
                null to R.string.movements_filter_all,
                MovementType.EXPENSE to R.string.movements_filter_expense,
                MovementType.INCOME to R.string.movements_filter_income,
            )
            options.forEach { (value, label) ->
                TypeChip(stringResource(label), selected = type == value) { onTypeSelected(value) }
            }
        }
        if (account != null) AccountFilterChip(account.name, onAccountRemoved)
    }
}

@Composable
private fun TypeChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = TukiTheme.colors
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(TukiShapes.pill)
            .background(if (selected) colors.lime else colors.background)
            .border(1.dp, if (selected) colors.lime else colors.border, TukiShapes.pill)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) colors.textOnLime else colors.textSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun AccountFilterChip(name: String, onRemove: () -> Unit) {
    val colors = TukiTheme.colors
    val description = stringResource(R.string.movements_remove_account_filter, name)
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(TukiShapes.pill)
            .background(colors.lime)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onRemove)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f, fill = false),
            color = colors.textOnLime,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = colors.textOnLime,
        )
    }
}

@Composable
internal fun EmptyMonth() = CenteredMessage(
    title = stringResource(R.string.movements_empty_title),
    message = stringResource(R.string.movements_empty_message),
    icon = R.drawable.ic_list,
)

@Composable
internal fun EmptyFilter() = CenteredMessage(
    title = null,
    message = stringResource(R.string.movements_empty_filter),
)

@Composable
internal fun MovementsError(onRetry: () -> Unit) = CenteredMessage(
    title = stringResource(R.string.movements_error_title),
    message = stringResource(R.string.movements_error_message),
    icon = R.drawable.ic_wifi_off,
) {
    TextButton(onClick = onRetry) {
        Text(stringResource(R.string.action_retry), color = TukiTheme.colors.text)
    }
}

@Composable
internal fun CenteredMessage(
    title: String?,
    message: String,
    icon: Int? = null,
    action: @Composable () -> Unit = {},
) {
    val colors = TukiTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = colors.textSecondary,
            )
        }
        if (title != null) {
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
        Text(message, color = colors.textSecondary, textAlign = TextAlign.Center)
        action()
    }
}

@Composable
internal fun MovementsSkeleton() {
    val pulse by rememberInfiniteTransition(label = "movements").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "pulse",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .graphicsLayer { alpha = pulse },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        listOf(104, 48, 56, 56, 56, 56).forEach { height ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(height.dp)
                    .background(TukiTheme.colors.track, TukiShapes.tile),
            )
        }
    }
}
