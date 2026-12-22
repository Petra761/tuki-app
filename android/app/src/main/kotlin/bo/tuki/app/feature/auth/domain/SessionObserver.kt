package bo.tuki.app.feature.auth.domain

// Permite que LoginUseCase notifique el inicio de sesión sin depender de Android ni StateFlow.
interface SessionObserver {
    fun onSessionStarted(accessToken: String, expiresAtMillis: Long)

    fun onSessionStarted(accessToken: String, expiresAtMillis: Long, userId: String) {
        onSessionStarted(accessToken, expiresAtMillis)
    }
}
