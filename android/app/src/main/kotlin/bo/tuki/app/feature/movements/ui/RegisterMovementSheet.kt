package bo.tuki.app.feature.movements.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiBottomSheet
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.movements.domain.MovementType

// Hoja que abre el botón `+`: elegir si se registra un gasto o un ingreso.
@Composable
fun RegisterMovementSheet(onSelect: (MovementType) -> Unit, onDismiss: () -> Unit) {
    val colors = TukiTheme.colors
    TukiBottomSheet(
        title = stringResource(R.string.register_movement_title),
        onDismiss = onDismiss,
    ) { closeThen ->
        MovementTypeRow(
            label = R.string.movement_expense,
            icon = R.drawable.ic_arrow_down_right,
            color = colors.expenseLarge,
            onClick = { closeThen { onSelect(MovementType.EXPENSE) } },
        )
        MovementTypeRow(
            label = R.string.movement_income,
            icon = R.drawable.ic_arrow_up_right,
            color = colors.income,
            onClick = { closeThen { onSelect(MovementType.INCOME) } },
        )
        HorizontalDivider(thickness = 0.5.dp, color = colors.border)
        TextButton(
            onClick = { closeThen(onDismiss) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(text = stringResource(R.string.action_cancel), color = colors.textSecondary)
        }
    }
}

@Composable
private fun MovementTypeRow(
    @StringRes label: Int,
    @DrawableRes icon: Int,
    color: Color,
    onClick: () -> Unit,
) {
    HorizontalDivider(thickness = 0.5.dp, color = TukiTheme.colors.border)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 40.dp)
                .background(color.copy(alpha = 0.14f), TukiShapes.tile),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = color,
            )
        }
        Text(text = stringResource(label), style = MaterialTheme.typography.bodyLarge)
    }
}
