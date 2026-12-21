package bo.tuki.app.feature.more.domain

// Perfil de la persona autenticada que entrega GET /api/v1/me.
data class UserProfile(val id: String, val email: String, val name: String?, val plan: String) {
    // Usa el nombre si existe; si viene vacío o nulo, cae a la parte local del correo.
    val displayName: String
        get() = name?.trim()?.takeIf { it.isNotEmpty() }
            ?: email.substringBefore('@').trim()

    val avatarInitial: String
        get() = displayName.firstOrNull()?.uppercase() ?: DEFAULT_INITIAL

    private companion object {
        const val DEFAULT_INITIAL = "T"
    }
}

sealed interface ProfileError {
    data object Unauthorized : ProfileError

    data object ServiceUnavailable : ProfileError

    data object NetworkError : ProfileError

    data object UnknownError : ProfileError
}

sealed interface ProfileResult {
    data class Success(val profile: UserProfile) : ProfileResult

    data class Failure(val error: ProfileError) : ProfileResult
}

interface ProfileRepository {
    suspend fun getProfile(): ProfileResult
}

class GetProfileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(): ProfileResult = repository.getProfile()
}
