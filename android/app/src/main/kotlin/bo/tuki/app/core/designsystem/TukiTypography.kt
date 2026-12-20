package bo.tuki.app.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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
// montos queden alineados en columna.
private fun TextStyle.withRubik() = copy(fontFamily = Rubik, fontFeatureSettings = "tnum")

// Escala de DESIGN.md, "Tipografía > Escala". El DESIGN.md no fija interlineados
// ni el prototipo tampoco: se usa cerca de 1,25 del tamaño y sin espaciado extra.
private fun tukiStyle(size: Int, weight: Int, lineHeight: Int) = TextStyle(
    fontSize = size.sp,
    fontWeight = FontWeight(weight),
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
).withRubik()

// Qué estilo de Material usa cada uso del DESIGN.md. Los estilos que el DESIGN.md
// no nombra conservan el tamaño de Material, pero con Rubik.
internal val TukiTypography: Typography = Typography().run {
    Typography(
        // Monto al registrar o en el detalle. Se achica si es largo; nunca se corta.
        displayLarge = tukiStyle(size = 44, weight = 700, lineHeight = 52),
        // Saldo total.
        displayMedium = tukiStyle(size = 32, weight = 700, lineHeight = 40),
        displaySmall = displaySmall.withRubik(),
        headlineLarge = headlineLarge.withRubik(),
        headlineMedium = headlineMedium.withRubik(),
        headlineSmall = headlineSmall.withRubik(),
        // Título de pantalla.
        titleLarge = tukiStyle(size = 19, weight = 600, lineHeight = 24),
        // Título de sección.
        titleMedium = tukiStyle(size = 16, weight = 600, lineHeight = 20),
        titleSmall = titleSmall.withRubik(),
        // Texto de filas con más peso, como el nombre de un movimiento.
        bodyLarge = tukiStyle(size = 14, weight = 500, lineHeight = 20),
        // Texto y filas.
        bodyMedium = tukiStyle(size = 14, weight = 400, lineHeight = 20),
        // Etiquetas, fechas y texto secundario.
        bodySmall = tukiStyle(size = 12, weight = 400, lineHeight = 16),
        // Monto de ingreso o de gasto grande (600). El gasto chico usa bodyMedium (400).
        labelLarge = tukiStyle(size = 14, weight = 600, lineHeight = 20),
        labelMedium = labelMedium.withRubik(),
        // Etiquetas de la barra inferior; la sección activa sube a 700.
        labelSmall = tukiStyle(size = 11, weight = 400, lineHeight = 14),
    )
}
