package bo.tuki.app.feature.auth.data

import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.LoginResult
import java.io.IOException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class AuthAccountRepositoryImplTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `registro exitoso devuelve la sesion`() = runBlocking {
        val dto = SessionDto(
            accessToken = "jwt-reg",
            expiresIn = 604800,
            user = UserDto("id-1", "carla@tuki.test", "Carla Soto", "free"),
        )
        val repository = AuthAccountRepositoryImpl(
            FakeAuthAccountApi(onRegister = { Response.success(201, dto) }),
            json,
        )

        val result = repository.register("Carla Soto", "carla@tuki.test", "clave1234")

        assertTrue(result is LoginResult.Success)
        assertEquals("jwt-reg", (result as LoginResult.Success).session.accessToken)
    }

    @Test
    fun `registro con correo repetido traduce email_taken`() = runBlocking {
        val body = """{"status":409,"title":"Conflict","code":"email_taken"}"""
        val repository = AuthAccountRepositoryImpl(
            FakeAuthAccountApi(onRegister = { errorResponse(409, body) }),
            json,
        )

        val result = repository.register("Carla", "carla@tuki.test", "clave1234")

        assertEquals(LoginResult.Failure(AuthError.EmailTaken), result)
    }

    @Test
    fun `google con token rechazado traduce invalid_google_token`() = runBlocking {
        val body = """{"status":401,"title":"Unauthorized","code":"invalid_google_token"}"""
        val repository = AuthAccountRepositoryImpl(
            FakeAuthAccountApi(onGoogle = { errorResponse(401, body) }),
            json,
        )

        val result = repository.loginWithGoogle("token-invalido")

        assertEquals(LoginResult.Failure(AuthError.InvalidGoogleToken), result)
    }

    @Test
    fun `google devuelve NetworkError ante IOException`() = runBlocking {
        val repository = AuthAccountRepositoryImpl(
            FakeAuthAccountApi(onGoogle = { throw IOException("sin red") }),
            json,
        )

        val result = repository.loginWithGoogle("token")

        assertEquals(LoginResult.Failure(AuthError.NetworkError), result)
    }

    @Test
    fun `registro devuelve ServiceUnavailable en 503`() = runBlocking {
        val repository = AuthAccountRepositoryImpl(
            FakeAuthAccountApi(onRegister = { errorResponse(503, "") }),
            json,
        )

        val result = repository.register("Carla", "carla@tuki.test", "clave1234")

        assertEquals(LoginResult.Failure(AuthError.ServiceUnavailable), result)
    }

    @Test
    fun `github exitoso devuelve la sesion`() = runBlocking {
        val dto = SessionDto(
            accessToken = "jwt-gh",
            expiresIn = 604800,
            user = UserDto("id-2", "dev@tuki.test", "Dev User", "free"),
        )
        var captured: GitHubLoginRequestDto? = null
        val repository = AuthAccountRepositoryImpl(
            FakeAuthAccountApi(
                onGitHub = { req ->
                    captured = req
                    Response.success(200, dto)
                },
            ),
            json,
        )

        val result = repository.loginWithGitHub("code-123", "tuki://oauth/github")

        assertTrue(result is LoginResult.Success)
        assertEquals("jwt-gh", (result as LoginResult.Success).session.accessToken)
        assertEquals(GitHubLoginRequestDto("code-123", "tuki://oauth/github"), captured)
    }

    @Test
    fun `github con codigo rechazado traduce invalid_github_code`() = runBlocking {
        val body = """{"status":401,"title":"Unauthorized","code":"invalid_github_code"}"""
        val repository = AuthAccountRepositoryImpl(
            FakeAuthAccountApi(onGitHub = { errorResponse(401, body) }),
            json,
        )

        val result = repository.loginWithGitHub("code-invalido", "tuki://oauth/github")

        assertEquals(LoginResult.Failure(AuthError.InvalidGitHubCode), result)
    }

    @Test
    fun `github devuelve NetworkError ante IOException y ServiceUnavailable en 503`() =
        runBlocking {
            val networkRepo = AuthAccountRepositoryImpl(
                FakeAuthAccountApi(onGitHub = { throw IOException("sin red") }),
                json,
            )
            assertEquals(
                LoginResult.Failure(AuthError.NetworkError),
                networkRepo.loginWithGitHub("code", "tuki://oauth/github"),
            )

            val serviceRepo = AuthAccountRepositoryImpl(
                FakeAuthAccountApi(onGitHub = { errorResponse(503, "") }),
                json,
            )
            assertEquals(
                LoginResult.Failure(AuthError.ServiceUnavailable),
                serviceRepo.loginWithGitHub("code", "tuki://oauth/github"),
            )
        }

    private fun errorResponse(status: Int, jsonBody: String): Response<SessionDto> =
        Response.error(status, jsonBody.toResponseBody("application/problem+json".toMediaType()))

    private class FakeAuthAccountApi(
        private val onRegister: suspend (RegisterRequestDto) -> Response<SessionDto> = {
            error("no usado")
        },
        private val onGoogle: suspend (GoogleLoginRequestDto) -> Response<SessionDto> = {
            error("no usado")
        },
        private val onGitHub: suspend (GitHubLoginRequestDto) -> Response<SessionDto> = {
            error("no usado")
        },
    ) : AuthAccountApi {
        override suspend fun register(request: RegisterRequestDto): Response<SessionDto> =
            onRegister(request)

        override suspend fun loginWithGoogle(request: GoogleLoginRequestDto): Response<SessionDto> =
            onGoogle(request)

        override suspend fun loginWithGitHub(request: GitHubLoginRequestDto): Response<SessionDto> =
            onGitHub(request)
    }
}
