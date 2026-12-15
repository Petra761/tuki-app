package bo.tuki.app.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Roles de color de android/DESIGN.md, sección "Roles". Las pantallas usan estos
// roles por nombre y nunca un color escrito a mano. Si cambia un valor, se cambia
// primero en el DESIGN.md y después aquí.
@Immutable
data class TukiColors(
    val background: Color,
    val surface: Color,
    val border: Color,
    val text: Color,
    val textSecondary: Color,
    val income: Color,
    val expenseLarge: Color,
    val expenseSmall: Color,
    // También es el color de error y de las acciones que borran o cierran.
    val expenseOnHighlight: Color,
    val highlight: Color,
    val textOnHighlight: Color,
    val secondaryOnHighlight: Color,
    val lime: Color,
    val textOnLime: Color,
    val track: Color,
    val segmentTrack: Color,
    val segmentThumb: Color,
    val bottomBar: Color,
)

val LightTukiColors = TukiColors(
    background = Color(0xFFF6F7F3),
    surface = Color(0xFFFFFFFF),
    border = Color(0xFFE3E6DF),
    text = Color(0xFF1B1F1D),
    textSecondary = Color(0xFF5E6662),
    income = Color(0xFF3C6B14),
    expenseLarge = Color(0xFFC4301B),
    expenseSmall = Color(0xFFB8450F),
    expenseOnHighlight = Color(0xFFC4301B),
    highlight = Color(0xFFEAF4CF),
    textOnHighlight = Color(0xFF1B1F1D),
    secondaryOnHighlight = Color(0xFF4D5750),
    lime = Color(0xFFC7F25A),
    textOnLime = Color(0xFF1B1F1D),
    track = Color(0xFFDDE2D8),
    segmentTrack = Color(0xFFE9ECE3),
    segmentThumb = Color(0xFFFFFFFF),
    bottomBar = Color(0xFFFFFFFF),
)

val DarkTukiColors = TukiColors(
    background = Color(0xFF162420),
    surface = Color(0xFF1C332E),
    border = Color(0xFF27443B),
    text = Color(0xFFF1F4ED),
    textSecondary = Color(0xFF9DB0A6),
    income = Color(0xFFC7F25A),
    expenseLarge = Color(0xFFFF6347),
    expenseSmall = Color(0xFFFD8443),
    expenseOnHighlight = Color(0xFFFF9078),
    highlight = Color(0xFF24473A),
    textOnHighlight = Color(0xFFF1F4ED),
    secondaryOnHighlight = Color(0xFFC9D6CE),
    lime = Color(0xFFC7F25A),
    textOnLime = Color(0xFF162420),
    track = Color(0xFF27443B),
    segmentTrack = Color(0xFF1C332E),
    segmentThumb = Color(0xFF2C5446),
    bottomBar = Color(0xFF12201C),
)

internal val LocalTukiColors = staticCompositionLocalOf { LightTukiColors }
