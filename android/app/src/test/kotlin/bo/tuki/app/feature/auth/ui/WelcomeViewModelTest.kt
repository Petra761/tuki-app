package bo.tuki.app.feature.auth.ui

import bo.tuki.app.feature.auth.data.GitHubAuthResult
import bo.tuki.app.feature.auth.data.GoogleCredentialResult
import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.AuthSession
import bo.tuki.app.feature.auth.domain.AuthUser
import bo.tuki.app.feature.auth.domain.GitHubAuthRepository
import bo.tuki.app.feature.auth.domain.GoogleAuthRepository
import bo.tuki.app.feature.auth.domain.LoginResult
import bo.tuki.app.feature.auth.domain.LoginWithGitHubUseCase
import bo.tuki.app.feature.auth.domain.LoginWithGoogleUseCase
import bo.tuki.app.feature.auth.domain.SessionObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class WelcomeViewModelTest {
    @Test
    fun `cancelar Google no muestra error`() = withViewModel { vm ->
        vm.onGoogleCredentialResult(GoogleCredentialResult.Cancelled)

        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `Google no disponible muestra GoogleUnavailable`() = withViewModel { vm ->
        vm.onGoogleCredentialResult(GoogleCredentialResult.Unavailable)

        assertEquals(AuthError.GoogleUnavailable, vm.uiState.value.error)
    }

    @Test
    fun `token valido inicia sesion sin errores`() = withViewModel(
        onGoogle = {
            LoginResult.Success(
                AuthSession("jwt-g", 3600, AuthUser("u-1", "ana@gmail.com", "Ana", "free")),
            )
        },
    ) { vm ->
        vm.onGoogleCredentialResult(GoogleCredentialResult.Success("google-id-token"))

        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `token rechazado por el backend muestra InvalidGoogleToken`() = withViewModel(
        onGoogle = { LoginResult.Failure(AuthError.InvalidGoogleToken) },
    ) { vm ->
        vm.onGoogleCredentialResult(GoogleCredentialResult.Success("mal-token"))

        assertEquals(AuthError.InvalidGoogleToken, vm.uiState.value.error)
    }

    @Test
    fun `cancelar GitHub no muestra error`() = withViewModel { vm ->
        vm.onGitHubAuthResult(GitHubAuthResult.Cancelled)

        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `GitHub no disponible muestra GitHubUnavailable y fija retryTarget`() =
        withViewModel { vm ->
            vm.onGitHubAuthResult(GitHubAuthResult.Unavailable)

            assertEquals(AuthError.GitHubUnavailable, vm.uiState.value.error)
            assertEquals(WelcomeRetryTarget.GITHUB, vm.uiState.value.retryTarget)
        }

    @Test
    fun `codigo de GitHub valido inicia sesion sin errores`() = withViewModel(
        onGitHub = { _, _ ->
            LoginResult.Success(
                AuthSession("jwt-gh", 3600, AuthUser("u-1", "ana@gh.test", "Ana", "free")),
            )
        },
    ) { vm ->
        vm.onGitHubAuthResult(GitHubAuthResult.Success("code-ok", "tuki://oauth/github"))

        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `codigo de GitHub rechazado muestra InvalidGitHubCode y fija retryTarget`() = withViewModel(
        onGitHub = { _, _ -> LoginResult.Failure(AuthError.InvalidGitHubCode) },
    ) { vm ->
        vm.onGitHubAuthResult(GitHubAuthResult.Success("code-malo", "tuki://oauth/github"))

        assertEquals(AuthError.InvalidGitHubCode, vm.uiState.value.error)
        assertEquals(WelcomeRetryTarget.GITHUB, vm.uiState.value.retryTarget)
    }

    private fun withViewModel(
        onGoogle: suspend (String) -> LoginResult = {
            LoginResult.Failure(AuthError.InvalidGoogleToken)
        },
        onGitHub: suspend (String, String) -> LoginResult = { _, _ ->
            LoginResult.Failure(AuthError.InvalidGitHubCode)
        },
        block: (WelcomeViewModel) -> Unit,
    ) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val noOpObserver = object : SessionObserver {
                override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) = Unit
            }
            val vm = WelcomeViewModel(
                loginWithGoogleUseCase = LoginWithGoogleUseCase(
                    googleAuthRepository = object : GoogleAuthRepository {
                        override suspend fun loginWithGoogle(idToken: String): LoginResult =
                            onGoogle(idToken)
                    },
                    sessionObserver = noOpObserver,
                ),
                coroutineScope = scope,
                slowLoadingDelayMillis = 10_000L,
                loginWithGitHubUseCase = LoginWithGitHubUseCase(
                    gitHubAuthRepository = object : GitHubAuthRepository {
                        override suspend fun loginWithGitHub(
                            code: String,
                            redirectUri: String,
                        ): LoginResult = onGitHub(code, redirectUri)
                    },
                    sessionObserver = noOpObserver,
                ),
            )
            block(vm)
        } finally {
            scope.cancel()
        }
    }
}
