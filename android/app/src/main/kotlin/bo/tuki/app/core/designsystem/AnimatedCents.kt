package bo.tuki.app.core.designsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// Duración máxima de una animación de la app (DESIGN.md, "Animaciones de Tuki").
const val TUKI_ANIMATION_MILLIS = 300

private const val STEPS = 1_000

// Cuenta desde cero al aparecer y desde el monto anterior cuando cambia. El avance va en
// milésimas para que el dinero siga siendo un entero en centavos.
@Composable
fun animatedCents(target: Long): Long {
    var from by remember { mutableLongStateOf(0L) }
    var to by remember { mutableLongStateOf(target) }
    val step = remember { Animatable(0, Int.VectorConverter) }
    LaunchedEffect(target) {
        if (target != to) {
            from = centsAt(from, to, step.value)
            to = target
            step.snapTo(0)
        }
        step.animateTo(STEPS, tween(TUKI_ANIMATION_MILLIS))
    }
    return centsAt(from, to, step.value)
}

private fun centsAt(from: Long, to: Long, step: Int): Long = from + (to - from) * step / STEPS
