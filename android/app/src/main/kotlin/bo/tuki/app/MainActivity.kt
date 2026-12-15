package bo.tuki.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import bo.tuki.app.core.designsystem.TukiTheme

// Punto de entrada de la app: aplica el tema y muestra la estructura principal.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TukiTheme {
                TukiApp()
            }
        }
    }
}
