package bo.tuki.app.feature.auth.ui

import bo.tuki.app.feature.auth.data.GoogleCredentialResult
import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.AuthSession
import bo.tuki.app.feature.auth.domain.AuthUser
import bo.tuki.app.feature.auth.domain.GoogleAuthRepository
import bo.tuki.app.feature.auth.domain.LoginResult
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

    private fun withViewModel(
        onGoogle: suspend (String) -> LoginResult = {
            LoginResult.Failure(AuthError.InvalidGoogleToken)
        },
        block: (WelcomeViewModel) -> Unit,
    ) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = WelcomeViewModel(
                loginWithGoogleUseCase = LoginWithGoogleUseCase(
                    googleAuthRepository = object : GoogleAuthRepository {
                        override suspend fun loginWithGoogle(idToken: String): LoginResult =
                            onGoogle(idToken)
                    },
                    sessionObserver = object : SessionObserver {
                        override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) =
                            Unit
                    },
                ),
                coroutineScope = scope,
                slowLoadingDelayMillis = 10_000L,
            )
            block(vm)
        } finally {
            scope.cancel()
        }
    }
}
