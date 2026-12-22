package bo.tuki.app.feature.accounts.ui

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp-xxhdpi")
class AutoFitAmountTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    // Con densidad 1 el fallo no se nota: por eso se prueba con la de un celular.
    @Test
    fun longAmountShrinksUntilItFits() {
        val amount = "+ Bs 99.999.999,99"
        compose.setContent {
            AutoFitAmount(amount, TextStyle(fontSize = 20.sp), Color.Black, Modifier.width(130.dp))
        }

        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(amount)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }

        val layout = layouts.single()
        // Lo que no entra pasa a una segunda línea oculta: se mide el texto completo.
        val fullWidth = layout.multiParagraph.maxIntrinsicWidth
        assertTrue(fullWidth <= layout.layoutInput.constraints.maxWidth)
    }
}
