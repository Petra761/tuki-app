package bo.tuki.app.feature.auth.data

import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.LoginResult
import java.io.IOException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class AuthRepositoryImplTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `devuelve sesion cuando el backend responde 200`() = runBlocking {
        val dto = SessionDto(
            accessToken = "jwt-123",
            expiresIn = 604800,
            user = UserDto(
                id = "id-1",
                email = "ana@tuki.test",
                name = "Ana Rojas",
                plan = "free",
            ),
        )
        val repository = AuthRepositoryImpl(FakeAuthApi { Response.success(dto) }, json)

        val result = repository.login("ana@tuki.test", "Demo1234")

        assertTrue(result is LoginResult.Success)
        val session = (result as LoginResult.Success).session
        assertEquals("jwt-123", session.accessToken)
        assertEquals(604800, session.expiresInSeconds)
        assertEquals("Ana Rojas", session.user.name)
    }

    @Test
    fun `acepta usuario con nombre nulo`() = runBlocking {
        val dto = SessionDto(
            accessToken = "jwt-456",
            expiresIn = 3600,
            user = UserDto(id = "id-2", email = "user@tuki.test", name = null, plan = "free"),
        )
        val repository = AuthRepositoryImpl(FakeAuthApi { Response.success(dto) }, json)

        val result = repository.login("user@tuki.test", "Demo1234") as LoginResult.Success

        assertNull(result.session.user.name)
    }

    @Test
    fun `traduce invalid_credentials a InvalidCredentials`() = runBlocking {
        val body = """{"status":401,"title":"Error","code":"invalid_credentials"}"""
        val repository = AuthRepositoryImpl(
            FakeAuthApi { errorResponse(401, body) },
            json,
        )

        val result = repository.login("ana@tuki.test", "mal")

        assertEquals(LoginResult.Failure(AuthError.InvalidCredentials), result)
    }

    @Test
    fun `traduce validation_error conservando los errores por campo`() = runBlocking {
        val body = """
            {"status":400,"title":"Invalid","code":"validation_error","errors":{"email":["invalido"]}}
        """.trimIndent()
        val repository = AuthRepositoryImpl(
            FakeAuthApi { errorResponse(400, body) },
            json,
        )

        val result = repository.login("mal", "Demo1234") as LoginResult.Failure

        assertEquals(
            AuthError.ValidationError(mapOf("email" to listOf("invalido"))),
            result.error,
        )
    }

    @Test
    fun `traduce 503 o service_unavailable a ServiceUnavailable`() = runBlocking {
        val repository = AuthRepositoryImpl(
            FakeAuthApi { errorResponse(503, """{"status":503,"code":"service_unavailable"}""") },
            json,
        )

        val result = repository.login("ana@tuki.test", "Demo1234")

        assertEquals(LoginResult.Failure(AuthError.ServiceUnavailable), result)
    }

    @Test
    fun `usa UnknownError ante codigo desconocido o cuerpo no valido`() = runBlocking {
        val unknownCodeRepo = AuthRepositoryImpl(
            FakeAuthApi { errorResponse(418, """{"status":418,"code":"otro_codigo"}""") },
            json,
        )
        val brokenBodyRepo = AuthRepositoryImpl(
            FakeAuthApi { errorResponse(500, "no-es-json") },
            json,
        )

        assertEquals(
            LoginResult.Failure(AuthError.UnknownError),
            unknownCodeRepo.login("ana@tuki.test", "Demo1234"),
        )
        assertEquals(
            LoginResult.Failure(AuthError.UnknownError),
            brokenBodyRepo.login("ana@tuki.test", "Demo1234"),
        )
    }

    @Test
    fun `traduce IOException a NetworkError`() = runBlocking {
        val repository = AuthRepositoryImpl(
            FakeAuthApi { throw IOException("sin red") },
            json,
        )

        val result = repository.login("ana@tuki.test", "Demo1234")

        assertEquals(LoginResult.Failure(AuthError.NetworkError), result)
    }

    private fun errorResponse(status: Int, jsonBody: String): Response<SessionDto> =
        Response.error(status, jsonBody.toResponseBody("application/problem+json".toMediaType()))

    private class FakeAuthApi(
        private val handler: suspend (LoginRequestDto) -> Response<SessionDto>,
    ) : AuthApi {
        override suspend fun login(request: LoginRequestDto): Response<SessionDto> =
            handler(request)
    }
}
