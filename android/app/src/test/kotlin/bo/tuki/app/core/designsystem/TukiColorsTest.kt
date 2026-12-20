package bo.tuki.app.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

// Vigila los mínimos de DESIGN.md, "Contrastes medidos": 4,5 a 1 para texto y 3 a 1
// para elementos gráficos. Falla si alguien cambia un color y deja de leerse.
class TukiColorsTest {
    @Test
    fun `los textos del tema claro se leen`() = assertReadable(LightTukiColors)

    @Test
    fun `los textos del tema oscuro se leen`() = assertReadable(DarkTukiColors)

    private fun assertReadable(colors: TukiColors) = with(colors) {
        assertContrast("texto sobre fondo", text, background, TEXT)
        assertContrast("texto sobre superficie", text, surface, TEXT)
        assertContrast("secundario sobre fondo", textSecondary, background, TEXT)
        assertContrast("secundario sobre superficie", textSecondary, surface, TEXT)
        assertContrast("ingreso sobre fondo", income, background, TEXT)
        assertContrast("gasto grande sobre fondo", expenseLarge, background, TEXT)
        assertContrast("gasto grande sobre superficie", expenseLarge, surface, TEXT)
        assertContrast("gasto chico sobre fondo", expenseSmall, background, TEXT)
        assertContrast("texto sobre destacada", textOnHighlight, highlight, TEXT)
        assertContrast("secundario sobre destacada", secondaryOnHighlight, highlight, TEXT)
        assertContrast("ingreso sobre destacada", income, highlight, TEXT)
        assertContrast("gasto sobre destacada", expenseOnHighlight, highlight, TEXT)
        assertContrast("texto sobre lima", textOnLime, lime, TEXT)
        assertContrast("gasto chico sobre pista", expenseSmall, track, GRAPHIC)
    }

    private fun assertContrast(pair: String, front: Color, back: Color, minimum: Float) {
        val lighter = maxOf(front.luminance(), back.luminance())
        val darker = minOf(front.luminance(), back.luminance())
        val contrast = (lighter + 0.05f) / (darker + 0.05f)
        assertTrue("$pair: $contrast es menor que $minimum", contrast >= minimum)
    }

    private companion object {
        const val TEXT = 4.5f
        const val GRAPHIC = 3f
    }
}
