package bo.tuki.app.feature.auth.data

import bo.tuki.app.core.network.parseProblemDetails
import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.GitHubAuthRepository
import bo.tuki.app.feature.auth.domain.GoogleAuthRepository
import bo.tuki.app.feature.auth.domain.LoginResult
import bo.tuki.app.feature.auth.domain.RegisterRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response

// Implementación de registro con correo y login con Google y GitHub contra el Gateway.
class AuthAccountRepositoryImpl(
    private val authAccountApi: AuthAccountApi,
    private val json: Json,
) : RegisterRepository,
    GoogleAuthRepository,
    GitHubAuthRepository {
    override suspend fun register(name: String, email: String, password: String): LoginResult =
        execute {
            authAccountApi.register(
                RegisterRequestDto(name = name, email = email, password = password),
            )
        }

    override suspend fun loginWithGoogle(idToken: String): LoginResult =
        execute { authAccountApi.loginWithGoogle(GoogleLoginRequestDto(idToken = idToken)) }

    override suspend fun loginWithGitHub(code: String, redirectUri: String): LoginResult = execute {
        authAccountApi.loginWithGitHub(
            GitHubLoginRequestDto(code = code, redirectUri = redirectUri),
        )
    }

    private suspend fun execute(call: suspend () -> Response<SessionDto>): LoginResult {
        val response = try {
            call()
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
            CODE_EMAIL_TAKEN -> AuthError.EmailTaken

            CODE_INVALID_GOOGLE_TOKEN -> AuthError.InvalidGoogleToken

            CODE_INVALID_GITHUB_CODE -> AuthError.InvalidGitHubCode

            CODE_VALIDATION_ERROR -> AuthError.ValidationError(problem.errors)

            CODE_SERVICE_UNAVAILABLE -> AuthError.ServiceUnavailable

            else -> when (response.code()) {
                502, 503, 504 -> AuthError.ServiceUnavailable
                else -> AuthError.UnknownError
            }
        }
    }

    private companion object {
        const val CODE_EMAIL_TAKEN = "email_taken"
        const val CODE_INVALID_GOOGLE_TOKEN = "invalid_google_token"
        const val CODE_INVALID_GITHUB_CODE = "invalid_github_code"
        const val CODE_VALIDATION_ERROR = "validation_error"
        const val CODE_SERVICE_UNAVAILABLE = "service_unavailable"
    }
}
