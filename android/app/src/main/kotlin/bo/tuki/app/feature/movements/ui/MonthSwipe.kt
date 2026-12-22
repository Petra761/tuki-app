package bo.tuki.app.feature.movements.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import java.time.YearMonth
import kotlinx.coroutines.launch

private val MONTH_SWIPE_THRESHOLD = 72.dp
private const val MONTH_MILLIS = 250

// El contenido acompaña al dedo a la mitad de su paso: cambia de mes, no se arrastra.
private const val DRAG_FRACTION = 0.5f
private const val ENTER_FRACTION = 0.2f

// Deslizar el contenido cambia de mes, como las flechas de la cabecera. No compite con
// deslizar una fila: la fila recibe el gesto primero. El mes nuevo entra desde su lado, se
// llegue como se llegue.
@Composable
internal fun Modifier.monthSwipe(
    month: YearMonth,
    enabled: Boolean,
    canGoForward: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
): Modifier {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    var width by remember { mutableIntStateOf(0) }
    var shownMonth by remember { mutableStateOf(month) }
    val threshold = with(LocalDensity.current) { MONTH_SWIPE_THRESHOLD.toPx() } * DRAG_FRACTION

    LaunchedEffect(month) {
        if (month != shownMonth) {
            val side = if (month > shownMonth) 1 else -1
            shownMonth = month
            offset.snapTo(side * width * ENTER_FRACTION)
            offset.animateTo(0f, tween(MONTH_MILLIS))
        }
    }
    return this
        .onSizeChanged { width = it.width }
        .draggable(
            state = rememberDraggableState { delta ->
                scope.launch { offset.snapTo(offset.value + delta * DRAG_FRACTION) }
            },
            orientation = Orientation.Horizontal,
            enabled = enabled,
            onDragStopped = {
                val released = offset.value
                when {
                    released >= threshold -> onPrevious()
                    released <= -threshold && canGoForward -> onNext()
                    else -> offset.animateTo(0f, tween(MONTH_MILLIS))
                }
            },
        )
        .graphicsLayer { translationX = offset.value }
}
