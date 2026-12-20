package bo.tuki.app.feature.auth.domain

interface GoogleAuthRepository {
    suspend fun loginWithGoogle(idToken: String): LoginResult
}
