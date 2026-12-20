package bo.tuki.app.feature.auth.data

import kotlinx.serialization.Serializable

// Esquemas JSON de POST /api/v1/auth/register y POST /api/v1/auth/google.
@Serializable
data class RegisterRequestDto(val name: String, val email: String, val password: String)

@Serializable
data class GoogleLoginRequestDto(val idToken: String)
