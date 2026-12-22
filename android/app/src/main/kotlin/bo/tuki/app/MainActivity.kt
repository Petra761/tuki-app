package bo.tuki.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.auth.data.GitHubOAuthCallbackBus
import org.koin.android.ext.android.inject

// Punto de entrada de la app: aplica el tema, muestra la estructura principal y reenvía
// el retorno OAuth de GitHub (tuki://oauth/github) a la pantalla de acceso activa.
class MainActivity : ComponentActivity() {
    private val gitHubCallbackBus: GitHubOAuthCallbackBus by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleGitHubCallbackIntent(intent)
        enableEdgeToEdge()
        setContent {
            TukiTheme {
                TukiApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleGitHubCallbackIntent(intent)
    }

    private fun handleGitHubCallbackIntent(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme == "tuki" && uri.host == "oauth" && uri.path == "/github") {
            gitHubCallbackBus.publish(uri.toString())
        }
    }
}
