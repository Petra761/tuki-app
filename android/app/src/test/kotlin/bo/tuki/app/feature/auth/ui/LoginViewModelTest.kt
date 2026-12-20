package bo.tuki.app.feature.auth.ui

import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.AuthRepository
import bo.tuki.app.feature.auth.domain.AuthSession
import bo.tuki.app.feature.auth.domain.AuthUser
import bo.tuki.app.feature.auth.domain.LoginResult
import bo.tuki.app.feature.auth.domain.LoginUseCase
import bo.tuki.app.feature.auth.domain.SessionObserver
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginViewModelTest {
    @Test
    fun `actualiza correo, validacion y visibilidad de contrasena`() = withViewModel(
        loginHandler = { _, _ -> LoginResult.Failure(AuthError.InvalidCredentials) },
    ) { vm ->
        vm.onEmailChanged("  ana@tuki.test ")
        vm.onPasswordChanged("Demo1234")
        vm.onTogglePasswordVisibility()

        val state = vm.uiState.value
        assertEquals("  ana@tuki.test ", state.email)
        assertTrue(state.isEmailValid)
        assertEquals("Demo1234", state.password)
        assertTrue(state.passwordVisible)
    }

    @Test
    fun `enfoca el correo cuando es invalido al enviar`() = withViewModel(
        loginHandler = { _, _ -> error("No debe llamar al repositorio") },
    ) { vm ->
        vm.onEmailChanged("correo-malo")
        vm.onPasswordChanged("Demo1234")

        vm.submit()

        val state = vm.uiState.value
        assertEquals(LoginEmailError.INVALID, state.emailError)
        assertNull(state.passwordError)
        assertEquals(LoginFocusTarget.EMAIL, state.focusTarget)
        assertFalse(state.isLoading)

        vm.onFocusHandled()
        assertNull(vm.uiState.value.focusTarget)
    }

    @Test
    fun `enfoca la contrasena cuando esta vacia y el correo es valido`() = withViewModel(
        loginHandler = { _, _ -> error("No debe llamar al repositorio") },
    ) { vm ->
        vm.onEmailChanged("ana@tuki.test")

        vm.submit()

        val state = vm.uiState.value
        assertNull(state.emailError)
        assertEquals(LoginPasswordError.EMPTY, state.passwordError)
        assertEquals(LoginFocusTarget.PASSWORD, state.focusTarget)
    }

    @Test
    fun `muestra aviso de espera lenta mientras el login tarda`() {
        val gate = CompletableDeferred<LoginResult>()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val vm = LoginViewModel(
                loginUseCase = LoginUseCase(
                    authRepository = FakeAuthRepository { _, _ -> gate.await() },
                    sessionObserver = NoOpSessionObserver,
                ),
                coroutineScope = scope,
                slowLoadingDelayMillis = 40L,
            )
            vm.onEmailChanged("ana@tuki.test")
            vm.onPasswordChanged("Demo1234")

            vm.submit()
            assertTrue(vm.uiState.value.isLoading)
            assertFalse(vm.uiState.value.isSlowLoading)

            runBlocking { delay(120L) }
            assertTrue(vm.uiState.value.isSlowLoading)

            gate.complete(LoginResult.Success(sampleSession()))
            runBlocking { delay(50L) }

            assertFalse(vm.uiState.value.isLoading)
            assertFalse(vm.uiState.value.isSlowLoading)
            assertNull(vm.uiState.value.error)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun `expone error de red y permite reintentar con exito`() {
        var attempts = 0
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = LoginViewModel(
                loginUseCase = LoginUseCase(
                    authRepository = FakeAuthRepository { _, _ ->
                        attempts += 1
                        if (attempts == 1) {
                            LoginResult.Failure(AuthError.NetworkError)
                        } else {
                            LoginResult.Success(sampleSession())
                        }
                    },
                    sessionObserver = NoOpSessionObserver,
                ),
                coroutineScope = scope,
                slowLoadingDelayMillis = 10_000L,
            )
            vm.onEmailChanged("ana@tuki.test")
            vm.onPasswordChanged("Demo1234")

            vm.submit()
            assertEquals(AuthError.NetworkError, vm.uiState.value.error)

            vm.retry()
            assertNull(vm.uiState.value.error)
            assertEquals(2, attempts)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun `expone invalid_credentials cuando la clave no coincide`() = withViewModel(
        loginHandler = { _, _ -> LoginResult.Failure(AuthError.InvalidCredentials) },
    ) { vm ->
        vm.onEmailChanged("ana@tuki.test")
        vm.onPasswordChanged("incorrecta")

        vm.submit()

        assertEquals(AuthError.InvalidCredentials, vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    private fun withViewModel(
        loginHandler: suspend (String, String) -> LoginResult,
        block: (LoginViewModel) -> Unit,
    ) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = LoginViewModel(
                loginUseCase = LoginUseCase(
                    authRepository = FakeAuthRepository(loginHandler),
                    sessionObserver = NoOpSessionObserver,
                ),
                coroutineScope = scope,
                slowLoadingDelayMillis = 10_000L,
            )
            block(vm)
        } finally {
            scope.cancel()
        }
    }

    private fun sampleSession() = AuthSession(
        accessToken = "jwt-ok",
        expiresInSeconds = 3600,
        user = AuthUser(id = "u-1", email = "ana@tuki.test", name = "Ana Rojas", plan = "free"),
    )

    private class FakeAuthRepository(
        private val handler: suspend (String, String) -> LoginResult,
    ) : AuthRepository {
        override suspend fun login(email: String, password: String): LoginResult =
            handler(email, password)
    }

    private object NoOpSessionObserver : SessionObserver {
        override fun onSessionStarted(accessToken: String, expiresAtMillis: Long) = Unit
    }
}
