package bo.tuki.app.feature.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.auth.data.GitHubAuthResult
import bo.tuki.app.feature.auth.data.GoogleCredentialResult
import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.LoginResult
import bo.tuki.app.feature.auth.domain.LoginWithGitHubUseCase
import bo.tuki.app.feature.auth.domain.LoginWithGoogleUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WelcomeRetryTarget {
    GOOGLE,
    GITHUB,
}

data class WelcomeUiState(
    val isLoading: Boolean = false,
    val isSlowLoading: Boolean = false,
    val error: AuthError? = null,
    val retryTarget: WelcomeRetryTarget = WelcomeRetryTarget.GOOGLE,
)

// Coordina el inicio de sesión con Google y GitHub desde la pantalla de bienvenida.
class WelcomeViewModel(
    private val loginWithGoogleUseCase: LoginWithGoogleUseCase,
    private val coroutineScope: CoroutineScope? = null,
    private val slowLoadingDelayMillis: Long = LoginViewModel.SLOW_LOADING_DELAY_MILLIS,
    private val loginWithGitHubUseCase: LoginWithGitHubUseCase? = null,
) : ViewModel() {
    private val scope: CoroutineScope
        get() = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    fun clearError() {
        _uiState.update { state -> state.copy(error = null) }
    }

    fun onGoogleCredentialResult(result: GoogleCredentialResult) {
        when (result) {
            is GoogleCredentialResult.Success -> signInWithGoogle(result.idToken)

            GoogleCredentialResult.Cancelled -> Unit

            GoogleCredentialResult.Unavailable -> {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        error = AuthError.GoogleUnavailable,
                        retryTarget = WelcomeRetryTarget.GOOGLE,
                    )
                }
            }

            GoogleCredentialResult.InvalidToken -> {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        error = AuthError.InvalidGoogleToken,
                        retryTarget = WelcomeRetryTarget.GOOGLE,
                    )
                }
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        performProviderLogin(WelcomeRetryTarget.GOOGLE) {
            loginWithGoogleUseCase(idToken)
        }
    }

    fun onGitHubAuthResult(result: GitHubAuthResult) {
        when (result) {
            is GitHubAuthResult.Success -> signInWithGitHub(result.code, result.redirectUri)

            GitHubAuthResult.Cancelled -> Unit

            GitHubAuthResult.Unavailable -> {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        error = AuthError.GitHubUnavailable,
                        retryTarget = WelcomeRetryTarget.GITHUB,
                    )
                }
            }

            GitHubAuthResult.InvalidCode -> {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        error = AuthError.InvalidGitHubCode,
                        retryTarget = WelcomeRetryTarget.GITHUB,
                    )
                }
            }
        }
    }

    fun signInWithGitHub(code: String, redirectUri: String) {
        val useCase = loginWithGitHubUseCase ?: return
        performProviderLogin(WelcomeRetryTarget.GITHUB) {
            useCase(code, redirectUri)
        }
    }

    private fun performProviderLogin(
        retryTarget: WelcomeRetryTarget,
        call: suspend () -> LoginResult,
    ) {
        if (_uiState.value.isLoading) return

        _uiState.update { state ->
            state.copy(
                isLoading = true,
                isSlowLoading = false,
                error = null,
                retryTarget = retryTarget,
            )
        }

        scope.launch {
            val slowTimer = launch {
                delay(slowLoadingDelayMillis)
                _uiState.update { state ->
                    if (state.isLoading) state.copy(isSlowLoading = true) else state
                }
            }

            try {
                when (val result = call()) {
                    is LoginResult.Success -> {
                        _uiState.update { state ->
                            state.copy(isLoading = false, isSlowLoading = false, error = null)
                        }
                    }

                    is LoginResult.Failure -> {
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                isSlowLoading = false,
                                error = result.error,
                                retryTarget = retryTarget,
                            )
                        }
                    }
                }
            } finally {
                slowTimer.cancel()
            }
        }
    }
}
