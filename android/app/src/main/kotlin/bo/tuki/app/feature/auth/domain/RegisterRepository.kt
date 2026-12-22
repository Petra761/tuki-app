package bo.tuki.app.feature.auth.domain

interface RegisterRepository {
    suspend fun register(name: String, email: String, password: String): LoginResult
}
