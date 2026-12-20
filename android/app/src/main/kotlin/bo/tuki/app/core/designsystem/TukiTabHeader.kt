package bo.tuki.app.core.designsystem

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Cabecera de las pestañas: título de pantalla a la izquierda (DESIGN.md,
// "Componentes"). Las pantallas secundarias tendrán su propia cabecera con volver o
// cerrar.
@Composable
fun TukiTabHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        color = TukiTheme.colors.text,
    )
}
