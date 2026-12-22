package bo.tuki.app.feature.auth.domain

// Caso de uso para iniciar sesión enviando el ID token de Google al backend (TK-62).
class LoginWithGoogleUseCase(
    private val googleAuthRepository: GoogleAuthRepository,
    private val sessionObserver: SessionObserver,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    suspend operator fun invoke(idToken: String): LoginResult {
        val result = googleAuthRepository.loginWithGoogle(idToken)
        if (result is LoginResult.Success) {
            val expiresAtMillis = clock() + result.session.expiresInSeconds * 1_000L
            sessionObserver.onSessionStarted(
                result.session.accessToken,
                expiresAtMillis,
                result.session.user.id,
            )
        }
        return result
    }
}
