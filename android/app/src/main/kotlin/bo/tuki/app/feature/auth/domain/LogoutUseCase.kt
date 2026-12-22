package bo.tuki.app.feature.auth.domain

// Cierra la sesión local borrando el token; el contrato no tiene endpoint de logout.
class LogoutUseCase(private val sessionClearer: SessionClearer) {
    operator fun invoke() {
        sessionClearer.clearSession()
    }
}
