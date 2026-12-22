package bo.tuki.app.feature.auth.domain

interface GitHubAuthRepository {
    suspend fun loginWithGitHub(code: String, redirectUri: String): LoginResult
}
