package bo.tuki.app.feature.auth.domain

// Contrato puro para cerrar la sesión sin acoplar LogoutUseCase a Android ni StateFlow.
interface SessionClearer {
    fun clearSession()
}
