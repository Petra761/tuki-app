package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTabHeader
import bo.tuki.app.core.offline.SyncStatusPill
import kotlinx.serialization.Serializable

// Ruta de la pestaña Cuentas en la navegación.
@Serializable
data object AccountsRoute

// Pantalla provisional: solo el título. Su contenido llega con TK-68 (ver mis cuentas).
@Composable
fun AccountsScreen(modifier: Modifier = Modifier, onOpenSync: () -> Unit = {}) {
    Column(modifier = modifier.fillMaxSize()) {
        TukiTabHeader(
            title = stringResource(R.string.title_accounts),
            trailing = { SyncStatusPill(onClick = onOpenSync) },
        )
    }
}
