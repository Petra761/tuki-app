package bo.tuki.app.core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import bo.tuki.app.R

// Botón flotante `+` (DESIGN.md, "Componentes"): lima con ícono oscuro y sin sombra.
// El borde lo separa del fondo claro, donde el lima casi no contrasta.
@Composable
fun TukiAddButton(onClick: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val turn by animateFloatAsState(if (isPressed) 90f else 0f, label = "addButton")
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.border(
            width = 0.5.dp,
            color = colors.textOnLime.copy(alpha = 0.25f),
            shape = TukiShapes.circle,
        ),
        shape = TukiShapes.circle,
        containerColor = colors.lime,
        contentColor = colors.textOnLime,
        interactionSource = interactionSource,
        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_plus),
            contentDescription = contentDescription,
            modifier = Modifier.size(26.dp).graphicsLayer { rotationZ = turn },
        )
    }
}
