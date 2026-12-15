package bo.tuki.app.core.designsystem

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Barra inferior de Tuki (DESIGN.md, "Componentes", y wireframe de navegación).
// Es propia y no el NavigationBar de Material porque más adelante flota como una
// burbuja y se funde con el borde al final del scroll. Por ahora queda pegada abajo,
// que es su estado "fundido". Medidas tomadas del prototipo.
@Composable
fun TukiBottomBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(TukiTheme.colors.bottomBar),
    ) {
        // Borde superior de 0,5, como las líneas entre filas.
        HorizontalDivider(thickness = 0.5.dp, color = TukiTheme.colors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 14.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            content = content,
        )
    }
}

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
                .background(
                    color = if (selected) colors.lime else colors.bottomBar,
                    shape = TukiShapes.pill,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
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
