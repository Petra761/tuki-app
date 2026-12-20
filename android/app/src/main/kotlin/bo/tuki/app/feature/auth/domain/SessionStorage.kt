package bo.tuki.app.feature.auth.domain

// Contrato de persistencia de la sesión. Nunca guarda la contraseña: solo el JWT
// y su momento de expiración en milisegundos desde epoch.
interface SessionStorage {
    fun saveToken(accessToken: String, expiresAtMillis: Long)

    fun getValidToken(nowMillis: Long): String?

    fun clear()
}
