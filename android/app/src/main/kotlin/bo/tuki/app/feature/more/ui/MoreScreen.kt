package bo.tuki.app.feature.more.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTabHeader
import bo.tuki.app.core.designsystem.TukiTheme
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

// Ruta de la pestaña Más en la navegación.
@Serializable
data object MoreRoute

@Composable
fun MoreScreen(
    modifier: Modifier = Modifier,
    viewModel: MoreViewModel = koinViewModel(),
    onCategories: () -> Unit = {},
) {
    val colors = TukiTheme.colors
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        TukiTabHeader(title = stringResource(R.string.title_more))

        TextButton(
            onClick = onCategories,
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = 16.dp,
            ).defaultMinSize(minHeight = 52.dp),
        ) {
            Icon(painterResource(R.drawable.ic_category), null, tint = colors.text)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.cat_title), Modifier.weight(1f), color = colors.text)
        }

        Spacer(modifier = Modifier.weight(1f))

        TextButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_logout),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.expenseOnHighlight,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_logout),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.expenseOnHighlight,
            )
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            shape = TukiShapes.dialog,
            containerColor = colors.background,
            title = {
                Text(
                    text = stringResource(R.string.logout_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.logout_dialog_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = colors.text,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                    shape = TukiShapes.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.lime,
                        contentColor = colors.textOnLime,
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_logout),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
        )
    }
}
