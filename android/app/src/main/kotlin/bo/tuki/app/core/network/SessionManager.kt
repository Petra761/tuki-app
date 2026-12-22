package bo.tuki.app.core.network

import bo.tuki.app.feature.auth.domain.SessionClearer
import bo.tuki.app.feature.auth.domain.SessionObserver
import bo.tuki.app.feature.auth.domain.SessionStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Mantiene el estado reactivo de la sesión sincronizado con el almacenamiento del token.
// Diferencia el cierre manual (borra caché local) del vencimiento del token (conserva
// cambios offline pendientes para subirlos al volver a iniciar sesión).
class SessionManager(
    private val storage: SessionStorage,
    private val clock: () -> Long = System::currentTimeMillis,
    private val onClearLocalData: () -> Unit = {},
    private val onSessionReady: () -> Unit = {},
) : SessionObserver,
    SessionClearer {
    private val initialToken = storage.getValidToken(clock())
    private val _isAuthenticated = MutableStateFlow(initialToken != null)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _isSessionExpired = MutableStateFlow(
        initialToken == null && storage.getLastUserId() != null,
    )
    val isSessionExpired: StateFlow<Boolean> = _isSessionExpired.asStateFlow()

    // Devuelve el token vigente; si venció, marca la sesión como vencida conservando
    // los datos offline del usuario actual.
    fun currentToken(): String? {
        val token = storage.getValidToken(clock())
        if (token == null && _isAuthenticated.value) {
            onTokenRejected()
        }
        return token
    }

    // Llamado cuando el backend responde 401 o expira el JWT.
    fun onTokenRejected() {
        storage.clear()
        _isAuthenticated.value = false
        if (storage.getLastUserId() != null) {
            _isSessionExpired.value = true
        }
    }

    override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) {
        storage.saveToken(accessToken, expiresAtMillis)
        _isAuthenticated.value = true
        _isSessionExpired.value = false
        onSessionReady()
    }

    override fun onSessionStarted(accessToken: String, expiresAtMillis: Long, userId: String) {
        val previousUserId = storage.getLastUserId()
        if (previousUserId != null && previousUserId != userId) {
            onClearLocalData()
        }
        storage.saveLastUserId(userId)
        storage.saveToken(accessToken, expiresAtMillis)
        _isAuthenticated.value = true
        _isSessionExpired.value = false
        onSessionReady()
    }

    override fun clearSession() {
        storage.clear()
        storage.clearLastUserId()
        _isAuthenticated.value = false
        _isSessionExpired.value = false
        onClearLocalData()
    }
}
