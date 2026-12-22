package bo.tuki.app.feature.auth.domain

interface AuthRepository {
    suspend fun login(email: String, password: String): LoginResult
}
