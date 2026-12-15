package bo.tuki.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import bo.tuki.app.core.designsystem.TukiTheme

// Punto de entrada de la app. Por ahora solo muestra el nombre; la escala de texto y la
// navegación se agregan en los siguientes pasos de TK-24.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TukiTheme {
                StartScreen()
            }
        }
    }
}

@Composable
private fun StartScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = TukiTheme.colors.background,
        contentColor = TukiTheme.colors.text,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = TukiTheme.colors.income,
            )
        }
    }
}
