package bo.tuki.app.core.designsystem

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Esquinas de DESIGN.md, "Forma y espacio". Las piezas propias de Tuki usan estas
// formas por nombre; las de Material toman las de TukiMaterialShapes.
object TukiShapes {
    // Tarjeta destacada (saldo o plan), hojas inferiores y diálogos.
    val highlightCard = RoundedCornerShape(28.dp)
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val dialog = RoundedCornerShape(28.dp)

    // Barra inferior en su estado de burbuja flotante.
    val bottomBar = RoundedCornerShape(30.dp)

    // Botón principal, chips y botones de cuenta o fecha.
    val pill = RoundedCornerShape(percent = 50)

    // Mosaico de ícono (también el de categoría) y fila de movimiento.
    val tile = RoundedCornerShape(14.dp)

    // Botones de volver, cerrar o agregar, y avatares.
    val circle = CircleShape
}

// Formas para los componentes de Material: chips en píldora, tarjetas y campos con
// 14, y diálogos, hojas y botón flotante con 28 (en un botón de 56 queda circular).
internal val TukiMaterialShapes = Shapes(
    extraSmall = TukiShapes.tile,
    small = TukiShapes.pill,
    medium = TukiShapes.tile,
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
