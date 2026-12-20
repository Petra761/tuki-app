package bo.tuki.app.feature.auth.data

import bo.tuki.app.core.network.parseProblemDetails
import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.AuthRepository
import bo.tuki.app.feature.auth.domain.LoginResult
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response

// Implementación de AuthRepository contra POST /api/v1/auth/login.
class AuthRepositoryImpl(private val authApi: AuthApi, private val json: Json) : AuthRepository {
    override suspend fun login(email: String, password: String): LoginResult {
        val response = try {
            authApi.login(LoginRequestDto(email = email, password = password))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            return LoginResult.Failure(AuthError.NetworkError)
        } catch (_: Exception) {
            return LoginResult.Failure(AuthError.UnknownError)
        }

        return if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                LoginResult.Success(body.toDomain())
            } else {
                LoginResult.Failure(AuthError.UnknownError)
            }
        } else {
            LoginResult.Failure(mapHttpError(response))
        }
    }

    private fun mapHttpError(response: Response<SessionDto>): AuthError {
        val rawError = runCatching { response.errorBody()?.string() }.getOrNull()
        val problem = parseProblemDetails(json, rawError)

        return when (problem?.code) {
            CODE_INVALID_CREDENTIALS -> AuthError.InvalidCredentials

            CODE_VALIDATION_ERROR -> AuthError.ValidationError(problem.errors)

            CODE_SERVICE_UNAVAILABLE -> AuthError.ServiceUnavailable

            else -> when (response.code()) {
                502, 503, 504 -> AuthError.ServiceUnavailable
                else -> AuthError.UnknownError
            }
        }
    }

    private companion object {
        const val CODE_INVALID_CREDENTIALS = "invalid_credentials"
        const val CODE_VALIDATION_ERROR = "validation_error"
        const val CODE_SERVICE_UNAVAILABLE = "service_unavailable"
    }
}
