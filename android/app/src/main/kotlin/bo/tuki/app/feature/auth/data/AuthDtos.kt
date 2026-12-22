package bo.tuki.app.feature.auth.data

import bo.tuki.app.feature.auth.domain.AuthSession
import bo.tuki.app.feature.auth.domain.AuthUser
import kotlinx.serialization.Serializable

// Esquemas JSON del backend (POST /api/v1/auth/login) definidos en openapi.yaml.
@Serializable
data class LoginRequestDto(val email: String, val password: String)

@Serializable
data class UserDto(val id: String, val email: String, val name: String? = null, val plan: String) {
    fun toDomain(): AuthUser = AuthUser(
        id = id,
        email = email,
        name = name,
        plan = plan,
    )
}

@Serializable
data class SessionDto(val accessToken: String, val expiresIn: Int, val user: UserDto) {
    fun toDomain(): AuthSession = AuthSession(
        accessToken = accessToken,
        expiresInSeconds = expiresIn,
        user = user.toDomain(),
    )
}
