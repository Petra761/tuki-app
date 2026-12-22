package bo.tuki.app.feature.auth.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import bo.tuki.app.BuildConfig
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate

// Pantalla que inició la autorización OAuth para evitar que otra pantalla en el backstack
// consuma el mismo retorno.
enum class GitHubOAuthOrigin {
    WELCOME,
    LOGIN,
}

sealed interface GitHubAuthResult {
    data class Success(val code: String, val redirectUri: String) : GitHubAuthResult

    data object Cancelled : GitHubAuthResult

    data object Unavailable : GitHubAuthResult

    data object InvalidCode : GitHubAuthResult
}

// Canal en memoria de consumo único entre MainActivity y la pantalla de acceso activa.
class GitHubOAuthCallbackBus {
    private val _pendingCallbackUri = MutableStateFlow<String?>(null)
    val pendingCallbackUri: StateFlow<String?> = _pendingCallbackUri.asStateFlow()

    fun publish(uriString: String) {
        if (GitHubOAuthClient.isCallbackUri(uriString)) {
            _pendingCallbackUri.value = uriString
        }
    }

    fun consume(): String? = _pendingCallbackUri.getAndUpdate { null }
}

// Construye y valida el flujo OAuth web de GitHub usando únicamente el Client ID público.
// El Client Secret nunca sale del backend.
class GitHubOAuthClient(
    private val clientId: String = BuildConfig.GITHUB_CLIENT_ID,
    private val stateGenerator: () -> String = { UUID.randomUUID().toString() },
) {
    private var pendingState: String? = null
    private var pendingOrigin: GitHubOAuthOrigin? = null

    fun buildAuthorizeUrl(origin: GitHubOAuthOrigin): String? {
        if (clientId.isBlank()) {
            return null
        }

        val state = stateGenerator()
        pendingState = state
        pendingOrigin = origin

        val encodedClientId = encode(clientId)
        val encodedScope = encode(SCOPE)
        val encodedRedirectUri = encode(REDIRECT_URI)
        val encodedState = encode(state)

        return "$AUTHORIZE_BASE_URL?client_id=$encodedClientId" +
            "&scope=$encodedScope" +
            "&redirect_uri=$encodedRedirectUri" +
            "&state=$encodedState"
    }

    fun launchAuthorize(context: Context, origin: GitHubOAuthOrigin): Boolean {
        val url = buildAuthorizeUrl(origin)
        if (url == null) {
            Log.w(TAG, "GITHUB_CLIENT_ID está vacío; falta tuki.githubClientId.")
            return false
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addCategory(Intent.CATEGORY_BROWSABLE)

        return try {
            context.startActivity(intent)
            true
        } catch (error: ActivityNotFoundException) {
            clearPending()
            Log.w(TAG, "No hay navegador disponible para abrir GitHub.", error)
            false
        }
    }

    fun isPendingFor(origin: GitHubOAuthOrigin): Boolean = pendingOrigin == origin

    fun parseCallback(uriString: String): GitHubAuthResult {
        val parsed = parseCallbackUri(uriString) ?: return GitHubAuthResult.InvalidCode
        val expectedState = pendingState
        clearPending()

        val params = parseQueryParams(parsed.rawQuery)
        val error = params["error"]
        if (error == ERROR_ACCESS_DENIED) {
            return GitHubAuthResult.Cancelled
        }
        if (error != null) {
            return GitHubAuthResult.InvalidCode
        }

        val returnedState = params["state"]
        if (expectedState == null || returnedState != expectedState) {
            return GitHubAuthResult.InvalidCode
        }

        val code = params["code"]
        if (code.isNullOrBlank()) {
            return GitHubAuthResult.InvalidCode
        }

        return GitHubAuthResult.Success(code = code, redirectUri = REDIRECT_URI)
    }

    private fun clearPending() {
        pendingState = null
        pendingOrigin = null
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name())

    private fun parseQueryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        return rawQuery.split('&')
            .mapNotNull { entry ->
                val separator = entry.indexOf('=')
                if (separator <= 0) {
                    null
                } else {
                    val key = URLDecoder.decode(
                        entry.substring(0, separator),
                        StandardCharsets.UTF_8.name(),
                    )
                    val value = URLDecoder.decode(
                        entry.substring(separator + 1),
                        StandardCharsets.UTF_8.name(),
                    )
                    key to value
                }
            }
            .toMap()
    }

    companion object {
        const val REDIRECT_URI = "tuki://oauth/github"
        const val SCOPE = "user:email"
        const val AUTHORIZE_BASE_URL = "https://github.com/login/oauth/authorize"

        private const val CALLBACK_SCHEME = "tuki"
        private const val CALLBACK_HOST = "oauth"
        private const val CALLBACK_PATH = "/github"
        private const val ERROR_ACCESS_DENIED = "access_denied"
        private const val TAG = "GitHubOAuthClient"

        fun isCallbackUri(uriString: String): Boolean = parseCallbackUri(uriString) != null

        private fun parseCallbackUri(uriString: String): URI? = runCatching {
            URI(uriString)
        }.getOrNull()?.takeIf { uri ->
            uri.scheme == CALLBACK_SCHEME &&
                uri.host == CALLBACK_HOST &&
                uri.path == CALLBACK_PATH
        }
    }
}
