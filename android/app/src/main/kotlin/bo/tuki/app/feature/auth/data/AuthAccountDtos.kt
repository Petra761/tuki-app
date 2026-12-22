package bo.tuki.app.feature.auth.data

import kotlinx.serialization.Serializable

// Esquemas JSON de POST /api/v1/auth/register, /auth/google y /auth/github.
@Serializable
data class RegisterRequestDto(val name: String, val email: String, val password: String)

@Serializable
data class GoogleLoginRequestDto(val idToken: String)

@Serializable
data class GitHubLoginRequestDto(val code: String, val redirectUri: String)
