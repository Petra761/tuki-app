package bo.tuki.app.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

// Cuánto hay que arrastrar la fila para que la acción se cumpla al soltar.
private val SWIPE_THRESHOLD = 96.dp
private const val SWIPE_MILLIS = 200

class SwipeAction(
    val label: String,
    @param:DrawableRes val icon: Int,
    val background: Color,
    val content: Color,
    // Verdadero si la fila se va de la pantalla; si no, vuelve a su lugar.
    val onSwipe: suspend () -> Boolean,
)

// Fila que se desliza hacia la derecha (`start`) o hacia la izquierda (`end`). Un lector de
// pantalla ofrece las mismas dos opciones como acciones de la fila.
@Composable
fun TukiSwipeRow(
    start: SwipeAction,
    end: SwipeAction,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    var width by remember { mutableIntStateOf(0) }
    val threshold = with(LocalDensity.current) { SWIPE_THRESHOLD.toPx() }
    val visibleAction by remember(start, end) {
        derivedStateOf {
            when {
                offset.value > 0f -> start
                offset.value < 0f -> end
                else -> null
            }
        }
    }
    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { width = it.width }
            .semantics {
                customActions = listOf(start, end).map { action ->
                    CustomAccessibilityAction(action.label) {
                        scope.launch { action.onSwipe() }
                        true
                    }
                }
            }
            .draggable(
                state = rememberDraggableState { delta ->
                    scope.launch { offset.snapTo(offset.value + delta) }
                },
                orientation = Orientation.Horizontal,
                onDragStopped = {
                    val released = offset.value
                    val action = when {
                        released >= threshold -> start
                        released <= -threshold -> end
                        else -> null
                    }
                    if (action === end) {
                        offset.animateTo(-width.toFloat(), tween(SWIPE_MILLIS))
                    }
                    if (action?.onSwipe() != true) offset.animateTo(0f, tween(SWIPE_MILLIS))
                },
            ),
    ) {
        visibleAction?.let { action ->
            ActionBackground(
                action = action,
                alignment = if (action === start) Alignment.CenterStart else Alignment.CenterEnd,
                modifier = Modifier.matchParentSize(),
            )
        }
        Box(
            Modifier
                .graphicsLayer { translationX = offset.value }
                .background(TukiTheme.colors.background),
        ) { content() }
    }
}

@Composable
private fun ActionBackground(
    action: SwipeAction,
    alignment: Alignment,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(action.background).clearAndSetSemantics {},
        contentAlignment = alignment,
    ) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(action.icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = action.content,
            )
            Text(
                text = action.label,
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.labelLarge,
                color = action.content,
            )
        }
    }
}
