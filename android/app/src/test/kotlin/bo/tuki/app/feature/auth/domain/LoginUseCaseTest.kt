package bo.tuki.app.feature.auth.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {
    @Test
    fun `normaliza el correo y guarda token con expiracion al iniciar sesion`() = runBlocking {
        var receivedEmail: String? = null
        var receivedPassword: String? = null
        val session = AuthSession(
            accessToken = "jwt-token",
            expiresInSeconds = 3600,
            user = AuthUser(
                id = "u-1",
                email = "ana@tuki.test",
                name = "Ana Rojas",
                plan = "free",
            ),
        )
        val repository = object : AuthRepository {
            override suspend fun login(email: String, password: String): LoginResult {
                receivedEmail = email
                receivedPassword = password
                return LoginResult.Success(session)
            }
        }
        val observer = FakeSessionObserver()
        val nowMillis = 1_000_000L
        val useCase = LoginUseCase(repository, observer, clock = { nowMillis })

        val result = useCase("  ana@tuki.test  ", "Demo1234")

        assertEquals(LoginResult.Success(session), result)
        assertEquals("ana@tuki.test", receivedEmail)
        assertEquals("Demo1234", receivedPassword)
        assertEquals("jwt-token", observer.savedToken)
        assertEquals(nowMillis + 3_600_000L, observer.savedExpiresAtMillis)
    }

    @Test
    fun `no guarda sesion cuando el login falla`() = runBlocking {
        val repository = object : AuthRepository {
            override suspend fun login(email: String, password: String): LoginResult =
                LoginResult.Failure(AuthError.InvalidCredentials)
        }
        val observer = FakeSessionObserver()
        val useCase = LoginUseCase(repository, observer)

        val result = useCase("ana@tuki.test", "incorrecta")

        assertTrue(result is LoginResult.Failure)
        assertEquals(AuthError.InvalidCredentials, (result as LoginResult.Failure).error)
        assertNull(observer.savedToken)
        assertNull(observer.savedExpiresAtMillis)
    }

    private class FakeSessionObserver : SessionObserver {
        var savedToken: String? = null
        var savedExpiresAtMillis: Long? = null

        override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) {
            savedToken = accessToken
            savedExpiresAtMillis = expiresAtMillis
        }
    }
}
