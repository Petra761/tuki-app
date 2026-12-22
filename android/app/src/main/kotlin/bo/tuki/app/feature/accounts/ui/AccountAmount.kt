package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

// Montos de una sola línea: achican la letra según el espacio para no cortarse nunca.
// Las cifras tabulares vienen del estilo de TukiTypography.
@Composable
internal fun AutoFitAmount(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    minFontSizeSp: Float = 10f,
    textAlign: TextAlign? = null,
    // Texto con el que se elige el tamaño: el final, cuando el monto se está animando.
    fitText: String = text,
) {
    BoxWithConstraints(modifier) {
        val base = style.fontSize.value
        val available = constraints.maxWidth.toFloat()
        // El ancho disponible viene en píxeles: la letra se compara en la misma unidad.
        val basePx = with(LocalDensity.current) { style.fontSize.toPx() }
        val estimated = fitText.length * basePx * 0.58f
        val fitted = if (available.isFinite() && available > 0f && estimated > available) {
            base * available / estimated
        } else {
            base
        }
        val fontSize = fitted.coerceIn(minFontSizeSp, base)
        Text(
            text = text,
            style = style.copy(fontSize = fontSize.sp),
            color = color,
            maxLines = 1,
            softWrap = false,
            textAlign = textAlign,
        )
    }
}
