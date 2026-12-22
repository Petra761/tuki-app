package bo.tuki.app.feature.auth.domain

// Caso de uso para iniciar sesión enviando el código OAuth de GitHub al backend (TK-66).
class LoginWithGitHubUseCase(
    private val gitHubAuthRepository: GitHubAuthRepository,
    private val sessionObserver: SessionObserver,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    suspend operator fun invoke(code: String, redirectUri: String): LoginResult {
        val result = gitHubAuthRepository.loginWithGitHub(code, redirectUri)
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
