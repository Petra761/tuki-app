package bo.tuki.app.feature.auth.ui

import bo.tuki.app.feature.auth.data.GitHubAuthResult
import bo.tuki.app.feature.auth.data.GoogleCredentialResult
import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.AuthRepository
import bo.tuki.app.feature.auth.domain.AuthSession
import bo.tuki.app.feature.auth.domain.AuthUser
import bo.tuki.app.feature.auth.domain.GitHubAuthRepository
import bo.tuki.app.feature.auth.domain.GoogleAuthRepository
import bo.tuki.app.feature.auth.domain.LoginResult
import bo.tuki.app.feature.auth.domain.LoginUseCase
import bo.tuki.app.feature.auth.domain.LoginWithGitHubUseCase
import bo.tuki.app.feature.auth.domain.LoginWithGoogleUseCase
import bo.tuki.app.feature.auth.domain.RegisterRepository
import bo.tuki.app.feature.auth.domain.RegisterUseCase
import bo.tuki.app.feature.auth.domain.SessionObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterAndGoogleViewModelTest {
    @Test
    fun `registro valida nombre y confirmacion antes de llamar al backend`() = withViewModel(
        onRegister = { _, _, _ -> error("no debe llamarse") },
    ) { vm ->
        vm.onSwitchMode(AuthMode.REGISTER)
        vm.onEmailChanged("carla@tuki.test")
        vm.onPasswordChanged("clave1234")
        vm.onConfirmPasswordChanged("otra12345")

        vm.submit()

        val state = vm.uiState.value
        assertEquals(LoginNameError.EMPTY, state.nameError)
        assertEquals(LoginConfirmPasswordError.MISMATCH, state.confirmPasswordError)
        assertEquals(LoginFocusTarget.NAME, state.focusTarget)
    }

    @Test
    fun `cambiar a modo entrar tras email_taken conserva el correo y limpia el error`() =
        withViewModel(
            onRegister = { _, _, _ -> LoginResult.Failure(AuthError.EmailTaken) },
        ) { vm ->
            vm.onSwitchMode(AuthMode.REGISTER)
            vm.onNameChanged("Carla Soto")
            vm.onEmailChanged("carla@tuki.test")
            vm.onPasswordChanged("clave1234")
            vm.onConfirmPasswordChanged("clave1234")

            vm.submit()
            assertEquals(AuthError.EmailTaken, vm.uiState.value.error)

            vm.onSwitchMode(AuthMode.LOGIN)
            val state = vm.uiState.value
            assertEquals(AuthMode.LOGIN, state.mode)
            assertEquals("carla@tuki.test", state.email)
            assertEquals("", state.password)
            assertNull(state.error)
        }

    @Test
    fun `google cancelado no muestra error`() = withViewModel { vm ->
        vm.onGoogleCredentialResult(GoogleCredentialResult.Cancelled)

        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `google exitoso llama al caso de uso y no deja error`() {
        var sentToken: String? = null
        withViewModel(
            onGoogle = { token ->
                sentToken = token
                LoginResult.Success(sampleSession())
            },
        ) { vm ->
            vm.onGoogleCredentialResult(GoogleCredentialResult.Success("google-jwt"))

            assertEquals("google-jwt", sentToken)
            assertNull(vm.uiState.value.error)
            assertFalse(vm.uiState.value.isLoading)
            assertTrue(vm.uiState.value.mode == AuthMode.LOGIN)
        }
    }

    @Test
    fun `google con token rechazado expone InvalidGoogleToken`() = withViewModel(
        onGoogle = { LoginResult.Failure(AuthError.InvalidGoogleToken) },
    ) { vm ->
        vm.onGoogleCredentialResult(GoogleCredentialResult.Success("mal-token"))

        assertEquals(AuthError.InvalidGoogleToken, vm.uiState.value.error)
    }

    @Test
    fun `github cancelado no muestra error`() = withViewModel { vm ->
        vm.onGitHubAuthResult(GitHubAuthResult.Cancelled)

        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `github exitoso llama al caso de uso y no marca attemptedSubmit`() {
        var sentCode: String? = null
        var sentRedirect: String? = null
        withViewModel(
            onGitHub = { code, redirectUri ->
                sentCode = code
                sentRedirect = redirectUri
                LoginResult.Success(sampleSession())
            },
        ) { vm ->
            vm.onGitHubAuthResult(GitHubAuthResult.Success("gh-code", "tuki://oauth/github"))

            assertEquals("gh-code", sentCode)
            assertEquals("tuki://oauth/github", sentRedirect)
            assertNull(vm.uiState.value.error)
            assertFalse(vm.uiState.value.isLoading)
            assertFalse(vm.uiState.value.attemptedSubmit)
        }
    }

    @Test
    fun `github con error fija retryTarget GITHUB sin marcar attemptedSubmit`() = withViewModel(
        onGitHub = { _, _ -> LoginResult.Failure(AuthError.NetworkError) },
    ) { vm ->
        vm.onGitHubAuthResult(GitHubAuthResult.Success("gh-code", "tuki://oauth/github"))

        assertEquals(AuthError.NetworkError, vm.uiState.value.error)
        assertEquals(AuthRetryTarget.GITHUB, vm.uiState.value.retryTarget)
        assertFalse(vm.uiState.value.attemptedSubmit)
    }

    @Test
    fun `google con error de red deja retryTarget en GOOGLE sin marcar envio del formulario`() =
        withViewModel(
            onGoogle = { LoginResult.Failure(AuthError.NetworkError) },
        ) { vm ->
            vm.onGoogleCredentialResult(GoogleCredentialResult.Success("google-jwt"))

            val state = vm.uiState.value
            assertEquals(AuthError.NetworkError, state.error)
            assertEquals(AuthRetryTarget.GOOGLE, state.retryTarget)
            assertFalse(state.attemptedSubmit)
        }

    @Test
    fun `formulario con error de red deja retryTarget en FORM`() = withViewModel(
        onLogin = { _, _ -> LoginResult.Failure(AuthError.NetworkError) },
    ) { vm ->
        vm.onEmailChanged("ana@tuki.test")
        vm.onPasswordChanged("Demo1234")

        vm.submit()

        val state = vm.uiState.value
        assertEquals(AuthError.NetworkError, state.error)
        assertEquals(AuthRetryTarget.FORM, state.retryTarget)
    }

    @Test
    fun `editar un campo o cambiar de modo tras error de google vuelve retryTarget a FORM`() =
        withViewModel(
            onGoogle = { LoginResult.Failure(AuthError.ServiceUnavailable) },
        ) { vm ->
            vm.onGoogleCredentialResult(GoogleCredentialResult.Success("google-jwt"))
            assertEquals(AuthRetryTarget.GOOGLE, vm.uiState.value.retryTarget)

            vm.onEmailChanged("ana@tuki.test")
            assertEquals(AuthRetryTarget.FORM, vm.uiState.value.retryTarget)
            assertNull(vm.uiState.value.error)

            vm.onGoogleCredentialResult(GoogleCredentialResult.Success("google-jwt"))
            assertEquals(AuthRetryTarget.GOOGLE, vm.uiState.value.retryTarget)

            vm.onSwitchMode(AuthMode.REGISTER)
            assertEquals(AuthRetryTarget.FORM, vm.uiState.value.retryTarget)
            assertNull(vm.uiState.value.error)
        }

    private fun withViewModel(
        onLogin: suspend (String, String) -> LoginResult = { _, _ ->
            LoginResult.Success(sampleSession())
        },
        onRegister: suspend (String, String, String) -> LoginResult = { _, _, _ ->
            LoginResult.Success(sampleSession())
        },
        onGoogle: suspend (String) -> LoginResult = { LoginResult.Success(sampleSession()) },
        onGitHub: suspend (String, String) -> LoginResult = { _, _ ->
            LoginResult.Success(sampleSession())
        },
        block: (LoginViewModel) -> Unit,
    ) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = LoginViewModel(
                loginUseCase = LoginUseCase(
                    authRepository = object : AuthRepository {
                        override suspend fun login(email: String, password: String): LoginResult =
                            onLogin(email, password)
                    },
                    sessionObserver = NoOpObserver,
                ),
                coroutineScope = scope,
                slowLoadingDelayMillis = 10_000L,
                registerUseCase = RegisterUseCase(
                    registerRepository = object : RegisterRepository {
                        override suspend fun register(
                            name: String,
                            email: String,
                            password: String,
                        ): LoginResult = onRegister(name, email, password)
                    },
                    sessionObserver = NoOpObserver,
                ),
                loginWithGoogleUseCase = LoginWithGoogleUseCase(
                    googleAuthRepository = object : GoogleAuthRepository {
                        override suspend fun loginWithGoogle(idToken: String): LoginResult =
                            onGoogle(idToken)
                    },
                    sessionObserver = NoOpObserver,
                ),
                loginWithGitHubUseCase = LoginWithGitHubUseCase(
                    gitHubAuthRepository = object : GitHubAuthRepository {
                        override suspend fun loginWithGitHub(
                            code: String,
                            redirectUri: String,
                        ): LoginResult = onGitHub(code, redirectUri)
                    },
                    sessionObserver = NoOpObserver,
                ),
            )
            block(vm)
        } finally {
            scope.cancel()
        }
    }

    private fun sampleSession() = AuthSession(
        accessToken = "jwt-ok",
        expiresInSeconds = 3600,
        user = AuthUser("u-1", "carla@tuki.test", "Carla Soto", "free"),
    )

    private object NoOpObserver : SessionObserver {
        override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) = Unit
    }
}
