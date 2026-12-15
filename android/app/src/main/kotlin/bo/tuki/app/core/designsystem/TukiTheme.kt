package bo.tuki.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

// Tema de la app: claro u oscuro según el sistema, con los mismos roles en ambos.
@Composable
fun TukiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkTukiColors else LightTukiColors
    CompositionLocalProvider(LocalTukiColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(darkTheme),
            typography = TukiTypography,
            shapes = TukiMaterialShapes,
            content = content,
        )
    }
}

// Acceso a los roles desde las pantallas: TukiTheme.colors.income, etc.
object TukiTheme {
    val colors: TukiColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTukiColors.current
}

// Traduce los roles al esquema de Material para que sus componentes salgan con la
// paleta de Tuki. Las piezas propias de Tuki (botón principal, barra inferior)
// usan los roles directamente.
//
// primary es el color de ingreso y no el lima: Material lo usa como texto, foco del
// campo e indicador de carga, y el lima sobre fondo claro solo llega a 1,2 de
// contraste. El lima va en los contenedores: el botón + (primaryContainer) y la
// pastilla de la sección activa (secondaryContainer).
private fun TukiColors.toMaterialColorScheme(darkTheme: Boolean): ColorScheme {
    // Texto sobre ingreso o error: blanco en claro, fondo oscuro en oscuro.
    val onAccent = if (darkTheme) background else surface
    val base = if (darkTheme) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = income,
        onPrimary = onAccent,
        primaryContainer = lime,
        onPrimaryContainer = textOnLime,
        inversePrimary = lime,
        secondary = income,
        onSecondary = onAccent,
        secondaryContainer = lime,
        onSecondaryContainer = textOnLime,
        tertiary = expenseSmall,
        onTertiary = onAccent,
        tertiaryContainer = highlight,
        onTertiaryContainer = textOnHighlight,
        background = background,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = segmentTrack,
        onSurfaceVariant = textSecondary,
        // Sin sombras ni tinte por elevación: todas las capas usan la superficie.
        surfaceTint = surface,
        surfaceBright = surface,
        surfaceDim = surface,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surface,
        error = expenseOnHighlight,
        onError = onAccent,
        outline = textSecondary,
        outlineVariant = border,
    )
}
