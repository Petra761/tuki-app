package bo.tuki.app.feature.movements.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.categories.ui.IconTile
import bo.tuki.app.feature.movements.domain.Movement

// Umbral provisional entre gasto chico y grande (DESIGN.md, "Gasto grande y gasto chico").
private const val LARGE_EXPENSE_CENTS = 15_000L

// Fila de un movimiento: la nota (o la categoría si no hay), su categoría y cuenta, y el
// monto con signo.
@Composable
internal fun MovementRow(movement: Movement, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    val effect = movement.balanceEffectCents
    val isSmallExpense = effect < 0 && effect > -LARGE_EXPENSE_CENTS
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.clearAndSetSemantics {}) { IconTile(movement.categoryIcon) }
        Column(Modifier.weight(1f)) {
            Text(
                text = movement.note ?: movement.categoryName,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (movement.note == null) {
                    movement.accountName
                } else {
                    "${movement.categoryName} · ${movement.accountName}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = moneyText(effect, withPlus = true),
            style = if (isSmallExpense) {
                MaterialTheme.typography.bodyMedium
            } else {
                MaterialTheme.typography.labelLarge
            },
            color = when {
                effect > 0 -> colors.income
                isSmallExpense -> colors.expenseSmall
                else -> colors.expenseLarge
            },
        )
    }
}
