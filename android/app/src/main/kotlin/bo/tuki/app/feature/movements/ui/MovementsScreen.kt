package bo.tuki.app.feature.movements.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTabHeader
import bo.tuki.app.core.offline.SyncStatusPill
import kotlinx.serialization.Serializable

// Ruta de la pestaña Movimientos en la navegación.
@Serializable
data object MovementsRoute

// Pantalla provisional: solo el título. Su contenido llega con TK-78 (ver mis movimientos).
@Composable
fun MovementsScreen(modifier: Modifier = Modifier, onOpenSync: () -> Unit = {}) {
    Column(modifier = modifier.fillMaxSize()) {
        TukiTabHeader(
            title = stringResource(R.string.title_movements),
            trailing = { SyncStatusPill(onClick = onOpenSync) },
        )
    }
}
