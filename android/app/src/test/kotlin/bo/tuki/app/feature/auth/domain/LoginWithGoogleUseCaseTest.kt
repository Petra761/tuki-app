package bo.tuki.app.feature.auth.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoginWithGoogleUseCaseTest {
    @Test
    fun `guarda la sesion cuando el backend valida el token de Google`() = runBlocking {
        var receivedToken: String? = null
        val session = AuthSession(
            accessToken = "jwt-google",
            expiresInSeconds = 3600,
            user = AuthUser("u-3", "ana@gmail.com", "Ana", "free"),
        )
        val repository = object : GoogleAuthRepository {
            override suspend fun loginWithGoogle(idToken: String): LoginResult {
                receivedToken = idToken
                return LoginResult.Success(session)
            }
        }
        val observer = RecordingObserver()
        val useCase = LoginWithGoogleUseCase(repository, observer, clock = { 5_000L })

        val result = useCase("google-id-token")

        assertEquals(LoginResult.Success(session), result)
        assertEquals("google-id-token", receivedToken)
        assertEquals("jwt-google", observer.token)
        assertEquals(5_000L + 3_600_000L, observer.expiresAtMillis)
    }

    @Test
    fun `no guarda sesion si Google no valida el token`() = runBlocking {
        val repository = object : GoogleAuthRepository {
            override suspend fun loginWithGoogle(idToken: String): LoginResult =
                LoginResult.Failure(AuthError.InvalidGoogleToken)
        }
        val observer = RecordingObserver()
        val useCase = LoginWithGoogleUseCase(repository, observer)

        val result = useCase("mal-token")

        assertEquals(LoginResult.Failure(AuthError.InvalidGoogleToken), result)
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
