package bo.tuki.app.feature.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.auth.data.GoogleCredentialResult
import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.LoginResult
import bo.tuki.app.feature.auth.domain.LoginWithGoogleUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WelcomeUiState(
    val isLoading: Boolean = false,
    val isSlowLoading: Boolean = false,
    val error: AuthError? = null,
)

// Coordina el inicio de sesión con Google desde la pantalla de bienvenida.
class WelcomeViewModel(
    private val loginWithGoogleUseCase: LoginWithGoogleUseCase,
    private val coroutineScope: CoroutineScope? = null,
    private val slowLoadingDelayMillis: Long = LoginViewModel.SLOW_LOADING_DELAY_MILLIS,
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
                    state.copy(isLoading = false, error = AuthError.GoogleUnavailable)
                }
            }

            GoogleCredentialResult.InvalidToken -> {
                _uiState.update { state ->
                    state.copy(isLoading = false, error = AuthError.InvalidGoogleToken)
                }
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        if (_uiState.value.isLoading) return

        _uiState.update { state ->
            state.copy(isLoading = true, isSlowLoading = false, error = null)
        }

        scope.launch {
            val slowTimer = launch {
                delay(slowLoadingDelayMillis)
                _uiState.update { state ->
                    if (state.isLoading) state.copy(isSlowLoading = true) else state
                }
            }

            try {
                when (val result = loginWithGoogleUseCase(idToken)) {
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
