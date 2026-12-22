package bo.tuki.app.core.network

import okhttp3.Interceptor
import okhttp3.Response

// Adjunta el JWT en las rutas protegidas y cierra la sesión local si el backend
// responde 401 en una de ellas (token vencido o inválido).
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isAuthRoute = path.startsWith(AUTH_PATH_PREFIX)
        val isPublicRoute = isAuthRoute || path == HEALTH_PATH

        val request = if (isPublicRoute) {
            original
        } else {
            val token = sessionManager.currentToken()
            if (token != null) {
                original.newBuilder()
                    .header(AUTHORIZATION_HEADER, "Bearer $token")
                    .build()
            } else {
                original
            }
        }

        val response = chain.proceed(request)

        // Un 401 en /auth/login significa credenciales incorrectas, no sesión vencida.
        if (response.code == HTTP_UNAUTHORIZED && !isAuthRoute) {
            sessionManager.onTokenRejected()
        }

        return response
    }

    private companion object {
        const val AUTHORIZATION_HEADER = "Authorization"
        const val AUTH_PATH_PREFIX = "/api/v1/auth/"
        const val HEALTH_PATH = "/api/v1/health"
        const val HTTP_UNAUTHORIZED = 401
    }
}
