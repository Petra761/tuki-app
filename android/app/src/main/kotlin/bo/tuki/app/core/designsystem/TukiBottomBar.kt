package bo.tuki.app.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp

// Separación de la burbuja con los bordes y su redondeo (DESIGN.md, "Formas").
private val BUBBLE_MARGIN = 12.dp
private val BUBBLE_BOTTOM_MARGIN = 6.dp
private val BUBBLE_RADIUS = 30.dp

// Barra inferior de Tuki (DESIGN.md, "Componentes", y wireframe de navegación). Es propia y
// no el NavigationBar de Material porque flota como una burbuja mientras queda contenido por
// bajar y se funde con el borde al final. Ocupa el mismo alto en los dos estados: solo
// cambia el dibujo del fondo, así el contenido y el botón `+` no saltan.
@Composable
fun TukiBottomBar(
    modifier: Modifier = Modifier,
    isFloating: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = TukiTheme.colors
    val floating = animateFloatAsState(
        targetValue = if (isFloating) 1f else 0f,
        animationSpec = tween(TUKI_ANIMATION_MILLIS),
        label = "bottomBar",
    )
    val navigationBars = WindowInsets.navigationBars
    Row(
        modifier = modifier
            .fillMaxWidth()
            // Un toque entre dos destinos no debe llegar a la fila que está detrás.
            .pointerInput(Unit) {}
            .drawBehind {
                val line = 0.5.dp.toPx()
                val bottom = navigationBars.getBottom(this) + BUBBLE_BOTTOM_MARGIN.toPx()
                // Fundida se dibuja un poco más grande que la pantalla: solo se ve la línea
                // de arriba, como entre dos filas.
                val side = lerp(-line, BUBBLE_MARGIN.toPx(), floating.value)
                val area = Size(
                    width = size.width - side * 2,
                    height = size.height - lerp(-line, bottom, floating.value),
                )
                val radius = CornerRadius(BUBBLE_RADIUS.toPx() * floating.value)
                drawRoundRect(colors.bottomBar, Offset(side, 0f), area, radius)
                drawRoundRect(colors.border, Offset(side, 0f), area, radius, Stroke(line))
            }
            .windowInsetsPadding(navigationBars)
            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 14.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        content = content,
    )
}

private val HOP_HEIGHT = 4.dp

// Un destino de la barra. La sección activa se marca con la pastilla lima, el ícono
// oscuro y la etiqueta en negrita: nunca solo con el color.
@Composable
fun RowScope.TukiBottomBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: Painter,
    label: String,
    // Texto completo para el lector de pantalla cuando la etiqueta va abreviada.
    description: String = label,
) {
    val colors = TukiTheme.colors
    // Toda la columna recibe el toque (área de 48 dp), pero el efecto de toque se
    // dibuja solo dentro de la píldora, no en un rectángulo que cubre la pestaña.
    val interactionSource = remember { MutableInteractionSource() }
    val pill by animateColorAsState(
        targetValue = if (selected) colors.lime else colors.lime.copy(alpha = 0f),
        animationSpec = tween(TUKI_ANIMATION_MILLIS),
        label = "pill",
    )
    // El ícono da un pequeño salto al elegir la sección, no al abrir la app.
    val hop = remember { Animatable(0f) }
    var wasSelected by remember { mutableStateOf(selected) }
    LaunchedEffect(selected) {
        if (selected && !wasSelected) {
            hop.animateTo(1f, tween(TUKI_ANIMATION_MILLIS / 2))
            hop.animateTo(0f, tween(TUKI_ANIMATION_MILLIS / 2))
        }
        wasSelected = selected
    }
    Column(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
            )
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 30.dp)
                .clip(TukiShapes.pill)
                .indication(interactionSource, ripple())
                .background(color = pill, shape = TukiShapes.pill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { translationY = -HOP_HEIGHT.toPx() * hop.value },
                tint = if (selected) colors.textOnLime else colors.textSecondary,
            )
        }
        Text(
            text = label,
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) colors.text else colors.textSecondary,
        )
    }
}
