package bo.tuki.app.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import bo.tuki.app.R

// Rubik va dentro de la app (res/font/rubik.ttf), no se descarga: es una fuente
// variable y esas no funcionan como fuentes descargables. Su licencia OFL viaja en
// assets/licenses/rubik-OFL.txt, como pide la propia licencia.
//
// Un mismo archivo sirve para todos los pesos: cada Font fija el eje wght.
internal val Rubik = FontFamily(
    listOf(300, 400, 500, 600, 700, 800, 900).map { weight ->
        Font(
            resId = R.font.rubik,
            weight = FontWeight(weight),
            variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
        )
    },
)

// Todas las cifras usan cifras tabulares (DESIGN.md, "Tipografía") para que los
// montos queden alineados en columna. Los tamaños por ahora son los de Material;
// la escala de Tuki se ajusta en un paso aparte.
private fun TextStyle.withRubik() = copy(fontFamily = Rubik, fontFeatureSettings = "tnum")

internal val TukiTypography: Typography = Typography().run {
    Typography(
        displayLarge = displayLarge.withRubik(),
        displayMedium = displayMedium.withRubik(),
        displaySmall = displaySmall.withRubik(),
        headlineLarge = headlineLarge.withRubik(),
        headlineMedium = headlineMedium.withRubik(),
        headlineSmall = headlineSmall.withRubik(),
        titleLarge = titleLarge.withRubik(),
        titleMedium = titleMedium.withRubik(),
        titleSmall = titleSmall.withRubik(),
        bodyLarge = bodyLarge.withRubik(),
        bodyMedium = bodyMedium.withRubik(),
        bodySmall = bodySmall.withRubik(),
        labelLarge = labelLarge.withRubik(),
        labelMedium = labelMedium.withRubik(),
        labelSmall = labelSmall.withRubik(),
    )
}
