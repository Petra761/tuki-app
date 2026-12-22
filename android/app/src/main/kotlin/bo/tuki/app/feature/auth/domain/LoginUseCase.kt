package bo.tuki.app.feature.auth.domain

// Caso de uso de inicio de sesión con correo y contraseña.
class LoginUseCase(
    private val authRepository: AuthRepository,
    private val sessionObserver: SessionObserver,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    suspend operator fun invoke(email: String, password: String): LoginResult {
        val normalizedEmail = LoginValidator.normalizeEmail(email)
        val result = authRepository.login(normalizedEmail, password)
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
