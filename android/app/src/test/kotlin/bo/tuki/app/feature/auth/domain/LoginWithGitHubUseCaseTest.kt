package bo.tuki.app.feature.auth.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoginWithGitHubUseCaseTest {
    @Test
    fun `login exitoso guarda token y expiracion en la sesion`() = runBlocking {
        var savedToken: String? = null
        var savedExpiresAt: Long? = null
        val useCase = LoginWithGitHubUseCase(
            gitHubAuthRepository = object : GitHubAuthRepository {
                override suspend fun loginWithGitHub(
                    code: String,
                    redirectUri: String,
                ): LoginResult {
                    assertEquals("gh-code", code)
                    assertEquals("tuki://oauth/github", redirectUri)
                    return LoginResult.Success(
                        AuthSession("jwt-gh", 3600, AuthUser("u-1", "ana@gh.test", "Ana", "free")),
                    )
                }
            },
            sessionObserver = object : SessionObserver {
                override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) {
                    savedToken = accessToken
                    savedExpiresAt = expiresAtMillis
                }
            },
            clock = { 10_000L },
        )

        val result = useCase("gh-code", "tuki://oauth/github")

        assertEquals("jwt-gh", savedToken)
        assertEquals(10_000L + 3_600_000L, savedExpiresAt)
        assertEquals(
            LoginResult.Success(
                AuthSession("jwt-gh", 3600, AuthUser("u-1", "ana@gh.test", "Ana", "free")),
            ),
            result,
        )
    }

    @Test
    fun `login fallido no guarda sesion y propaga el error`() = runBlocking {
        var savedToken: String? = null
        val useCase = LoginWithGitHubUseCase(
            gitHubAuthRepository = object : GitHubAuthRepository {
                override suspend fun loginWithGitHub(
                    code: String,
                    redirectUri: String,
                ): LoginResult = LoginResult.Failure(AuthError.InvalidGitHubCode)
            },
            sessionObserver = object : SessionObserver {
                override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) {
                    savedToken = accessToken
                }
            },
        )

        val result = useCase("mal-code", "tuki://oauth/github")

        assertNull(savedToken)
        assertEquals(LoginResult.Failure(AuthError.InvalidGitHubCode), result)
    }
}
