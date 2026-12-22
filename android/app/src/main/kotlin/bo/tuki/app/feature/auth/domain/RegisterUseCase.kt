package bo.tuki.app.feature.auth.domain

// Caso de uso para crear cuenta con nombre, correo y contraseña (TK-62).
class RegisterUseCase(
    private val registerRepository: RegisterRepository,
    private val sessionObserver: SessionObserver,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    suspend operator fun invoke(name: String, email: String, password: String): LoginResult {
        val normalizedName = RegisterValidator.normalizeName(name)
        val normalizedEmail = LoginValidator.normalizeEmail(email)
        val result = registerRepository.register(normalizedName, normalizedEmail, password)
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
