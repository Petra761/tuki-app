package bo.tuki.app.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Lo que comparten la barra inferior y la pantalla que tiene detrás.
@Stable
class TukiBottomBarState {
    // Flota como burbuja mientras queda contenido por bajar; si no, se funde con el borde.
    var isFloating by mutableStateOf(false)

    // Alto que ocupa la barra: el contenido pasa por detrás y lo deja libre al final.
    var height by mutableStateOf(0.dp)
}

val LocalTukiBottomBarState = staticCompositionLocalOf { TukiBottomBarState() }

// Espacio que una pantalla con barra inferior deja libre al final de su contenido.
val bottomBarHeight: Dp
    @Composable get() = LocalTukiBottomBarState.current.height

// La pantalla avisa a la barra si todavía queda contenido por bajar.
@Composable
fun BottomBarFollowsScroll(canScrollForward: () -> Boolean) {
    val bar = LocalTukiBottomBarState.current
    val current by rememberUpdatedState(canScrollForward)
    LaunchedEffect(bar) { snapshotFlow { current() }.collect { bar.isFloating = it } }
}
