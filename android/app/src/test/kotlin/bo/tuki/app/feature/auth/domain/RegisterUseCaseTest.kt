package bo.tuki.app.feature.auth.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RegisterUseCaseTest {
    @Test
    fun `normaliza nombre y correo y guarda sesion cuando el registro tiene exito`() = runBlocking {
        var sentName: String? = null
        var sentEmail: String? = null
        val session = AuthSession(
            accessToken = "jwt-register",
            expiresInSeconds = 7200,
            user = AuthUser("u-2", "carla@tuki.test", "Carla Soto", "free"),
        )
        val repository = object : RegisterRepository {
            override suspend fun register(
                name: String,
                email: String,
                password: String,
            ): LoginResult {
                sentName = name
                sentEmail = email
                return LoginResult.Success(session)
            }
        }
        val observer = RecordingObserver()
        val useCase = RegisterUseCase(repository, observer, clock = { 10_000L })

        val result = useCase("  Carla Soto  ", "  carla@tuki.test ", "clave1234")

        assertEquals(LoginResult.Success(session), result)
        assertEquals("Carla Soto", sentName)
        assertEquals("carla@tuki.test", sentEmail)
        assertEquals("jwt-register", observer.token)
        assertEquals(10_000L + 7_200_000L, observer.expiresAtMillis)
    }

    @Test
    fun `no guarda sesion cuando el correo ya existe`() = runBlocking {
        val repository = object : RegisterRepository {
            override suspend fun register(
                name: String,
                email: String,
                password: String,
            ): LoginResult = LoginResult.Failure(AuthError.EmailTaken)
        }
        val observer = RecordingObserver()
        val useCase = RegisterUseCase(repository, observer)

        val result = useCase("Carla", "carla@tuki.test", "clave1234")

        assertEquals(LoginResult.Failure(AuthError.EmailTaken), result)
        assertNull(observer.token)
    }

    private class RecordingObserver : SessionObserver {
        var token: String? = null
        var expiresAtMillis: Long? = null

        override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) {
            token = accessToken
            this.expiresAtMillis = expiresAtMillis
        }
    }
}
