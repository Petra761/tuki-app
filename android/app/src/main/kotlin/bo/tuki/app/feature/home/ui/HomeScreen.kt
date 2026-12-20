package bo.tuki.app.feature.home.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTabHeader
import kotlinx.serialization.Serializable

// Ruta de la pestaña Inicio en la navegación.
@Serializable
data object HomeRoute

// Pantalla provisional: solo el título. Su contenido llega con TK-82 (ver mi saldo total en el inicio).
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        TukiTabHeader(title = stringResource(R.string.title_home))
    }
}
