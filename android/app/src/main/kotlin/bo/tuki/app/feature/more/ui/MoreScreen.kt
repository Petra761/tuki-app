package bo.tuki.app.feature.more.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTabHeader
import kotlinx.serialization.Serializable

// Ruta de la pestaña Más en la navegación.
@Serializable
data object MoreRoute

// Pantalla provisional: solo el título. Su contenido llega con TK-85 (ver mi perfil en ajustes).
@Composable
fun MoreScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        TukiTabHeader(title = stringResource(R.string.title_more))
    }
}
