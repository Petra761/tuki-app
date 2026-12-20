package bo.tuki.app.core.network

import bo.tuki.app.feature.auth.domain.SessionClearer
import bo.tuki.app.feature.auth.domain.SessionObserver
import bo.tuki.app.feature.auth.domain.SessionStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Mantiene el estado reactivo de la sesión sincronizado con el almacenamiento del token.
class SessionManager(
    private val storage: SessionStorage,
    private val clock: () -> Long = System::currentTimeMillis,
) : SessionObserver,
    SessionClearer {
    private val _isAuthenticated = MutableStateFlow(storage.getValidToken(clock()) != null)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    // Devuelve el token vigente; si venció, limpia el estado para volver al login.
    fun currentToken(): String? {
        val token = storage.getValidToken(clock())
        if (token == null && _isAuthenticated.value) {
            _isAuthenticated.value = false
        }
        return token
    }

    override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) {
        storage.saveToken(accessToken, expiresAtMillis)
        _isAuthenticated.value = true
    }

    override fun clearSession() {
        storage.clear()
        _isAuthenticated.value = false
    }
}
