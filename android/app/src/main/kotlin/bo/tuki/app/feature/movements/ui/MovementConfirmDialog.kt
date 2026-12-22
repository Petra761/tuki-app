package bo.tuki.app.feature.movements.ui

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme

// Diálogo para confirmar algo que no se puede deshacer: descartar o eliminar.
@Composable
internal fun MovementConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = TukiTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = TukiShapes.dialog,
        containerColor = colors.background,
        title = {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.text)
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(dismissLabel, color = colors.text)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = TukiShapes.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.lime,
                    contentColor = colors.textOnLime,
                ),
            ) { Text(confirmLabel) }
        },
    )
}
