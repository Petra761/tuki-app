package bo.tuki.app.feature.movements.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.categories.ui.IconTile
import bo.tuki.app.feature.movements.domain.Movement

// Umbral provisional entre gasto chico y grande (DESIGN.md, "Gasto grande y gasto chico").
private const val LARGE_EXPENSE_CENTS = 15_000L

internal fun isSmallExpense(effectCents: Long) =
    effectCents < 0 && effectCents > -LARGE_EXPENSE_CENTS

// Color del monto según su efecto en el saldo.
@Composable
internal fun movementTint(effectCents: Long): Color = when {
    effectCents > 0 -> TukiTheme.colors.income
    isSmallExpense(effectCents) -> TukiTheme.colors.expenseSmall
    else -> TukiTheme.colors.expenseLarge
}

// Fila de un movimiento: la nota (o la categoría si no hay), su categoría y cuenta, y el
// monto con signo.
@Composable
internal fun MovementRow(movement: Movement, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    val effect = movement.balanceEffectCents
    val isSmallExpense = isSmallExpense(effect)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(
                onClickLabel = stringResource(R.string.movement_open),
                role = Role.Button,
                onClick = onClick,
            )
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
            color = movementTint(effect),
        )
    }
}
