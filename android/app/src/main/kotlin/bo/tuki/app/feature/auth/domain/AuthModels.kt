package bo.tuki.app.feature.auth.domain

// Datos básicos del usuario que devuelve el backend al iniciar sesión.
data class AuthUser(val id: String, val email: String, val name: String?, val plan: String)

// Sesión entregada por el backend: solo el token, su vigencia y los datos del usuario.
data class AuthSession(val accessToken: String, val expiresInSeconds: Int, val user: AuthUser)

// Errores posibles al iniciar sesión o registrarse, alineados con docs/api/contrato-de-api.md.
sealed interface AuthError {
    data object InvalidCredentials : AuthError

    data object EmailTaken : AuthError

    data object InvalidGoogleToken : AuthError

    data object GoogleUnavailable : AuthError

    data object InvalidGitHubCode : AuthError

    data object GitHubUnavailable : AuthError

    data class ValidationError(val fieldErrors: Map<String, List<String>> = emptyMap()) : AuthError

    data object ServiceUnavailable : AuthError

    data object NetworkError : AuthError

    data object UnknownError : AuthError
}

sealed interface LoginResult {
    data class Success(val session: AuthSession) : LoginResult

    data class Failure(val error: AuthError) : LoginResult
}
