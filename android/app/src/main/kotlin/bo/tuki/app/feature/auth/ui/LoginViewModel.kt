package bo.tuki.app.feature.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.auth.data.GitHubAuthResult
import bo.tuki.app.feature.auth.data.GoogleCredentialResult
import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.LoginResult
import bo.tuki.app.feature.auth.domain.LoginUseCase
import bo.tuki.app.feature.auth.domain.LoginValidator
import bo.tuki.app.feature.auth.domain.LoginWithGitHubUseCase
import bo.tuki.app.feature.auth.domain.LoginWithGoogleUseCase
import bo.tuki.app.feature.auth.domain.RegisterUseCase
import bo.tuki.app.feature.auth.domain.RegisterValidator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Coordina la validación y el envío en modo Entrar, Crear cuenta, Google y GitHub.
class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val coroutineScope: CoroutineScope? = null,
    private val slowLoadingDelayMillis: Long = SLOW_LOADING_DELAY_MILLIS,
    private val registerUseCase: RegisterUseCase? = null,
    private val loginWithGoogleUseCase: LoginWithGoogleUseCase? = null,
    private val loginWithGitHubUseCase: LoginWithGitHubUseCase? = null,
) : ViewModel() {
    private val scope: CoroutineScope
        get() = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onSwitchMode(mode: AuthMode) {
        _uiState.update { state ->
            state.copy(
                mode = mode,
                password = "",
                confirmPassword = "",
                passwordVisible = false,
                attemptedSubmit = false,
                nameError = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                confirmPasswordMatches = false,
                error = null,
                retryTarget = AuthRetryTarget.FORM,
                focusTarget = null,
            )
        }
    }

    fun onNameChanged(value: String) {
        _uiState.update { state ->
            val nameError = if (state.attemptedSubmit) validateName(value) else null
            state.copy(
                name = value,
                nameError = nameError,
                error = null,
                retryTarget = AuthRetryTarget.FORM,
            )
        }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { state ->
            val isValid = LoginValidator.isValidEmail(value)
            state.copy(
                email = value,
                isEmailValid = isValid,
                emailError = if (state.attemptedSubmit && !isValid) {
                    LoginEmailError.INVALID
                } else {
                    null
                },
                error = null,
                retryTarget = AuthRetryTarget.FORM,
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { state ->
            val passwordError = if (state.attemptedSubmit) {
                validatePassword(state.mode, value)
            } else {
                null
            }
            val matches = state.mode == AuthMode.REGISTER &&
                RegisterValidator.passwordsMatch(value, state.confirmPassword)
            val confirmError = if (state.mode == AuthMode.REGISTER) {
                computeConfirmError(value, state.confirmPassword, state.attemptedSubmit)
            } else {
                null
            }
            state.copy(
                password = value,
                passwordError = passwordError,
                confirmPasswordError = confirmError,
                confirmPasswordMatches = matches,
                error = null,
                retryTarget = AuthRetryTarget.FORM,
            )
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { state ->
            val matches = RegisterValidator.passwordsMatch(state.password, value)
            val confirmError = computeConfirmError(state.password, value, state.attemptedSubmit)
            state.copy(
                confirmPassword = value,
                confirmPasswordError = confirmError,
                confirmPasswordMatches = matches,
                error = null,
                retryTarget = AuthRetryTarget.FORM,
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { state -> state.copy(passwordVisible = !state.passwordVisible) }
    }

    fun onFocusHandled() {
        _uiState.update { state -> state.copy(focusTarget = null) }
    }

    fun clearError() {
        _uiState.update { state ->
            state.copy(error = null, retryTarget = AuthRetryTarget.FORM)
        }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isLoading) return

        when (current.mode) {
            AuthMode.LOGIN -> submitLogin(current)
            AuthMode.REGISTER -> submitRegister(current)
        }
    }

    fun retry() = submit()

    fun onGoogleCredentialResult(result: GoogleCredentialResult) {
        when (result) {
            is GoogleCredentialResult.Success -> signInWithGoogle(result.idToken)

            GoogleCredentialResult.Cancelled -> Unit

            GoogleCredentialResult.Unavailable -> {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        error = AuthError.GoogleUnavailable,
                        retryTarget = AuthRetryTarget.GOOGLE,
                    )
                }
            }

            GoogleCredentialResult.InvalidToken -> {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        error = AuthError.InvalidGoogleToken,
                        retryTarget = AuthRetryTarget.GOOGLE,
                    )
                }
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        val useCase = loginWithGoogleUseCase ?: return
        if (_uiState.value.isLoading) return
        performAuthCall(
            retryTarget = AuthRetryTarget.GOOGLE,
            markFormAttempted = false,
        ) { useCase(idToken) }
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
                        retryTarget = AuthRetryTarget.GITHUB,
                    )
                }
            }

            GitHubAuthResult.InvalidCode -> {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        error = AuthError.InvalidGitHubCode,
                        retryTarget = AuthRetryTarget.GITHUB,
                    )
                }
            }
        }
    }

    fun signInWithGitHub(code: String, redirectUri: String) {
        val useCase = loginWithGitHubUseCase ?: return
        if (_uiState.value.isLoading) return
        performAuthCall(
            retryTarget = AuthRetryTarget.GITHUB,
            markFormAttempted = false,
        ) { useCase(code, redirectUri) }
    }

    private fun submitLogin(current: LoginUiState) {
        val emailError = if (LoginValidator.isValidEmail(current.email)) {
            null
        } else {
            LoginEmailError.INVALID
        }
        val passwordError = if (LoginValidator.isValidPassword(current.password)) {
            null
        } else {
            LoginPasswordError.EMPTY
        }

        if (emailError != null || passwordError != null) {
            _uiState.update { state ->
                state.copy(
                    attemptedSubmit = true,
                    emailError = emailError,
                    passwordError = passwordError,
                    error = null,
                    focusTarget = if (emailError != null) {
                        LoginFocusTarget.EMAIL
                    } else {
                        LoginFocusTarget.PASSWORD
                    },
                )
            }
            return
        }

        performAuthCall { loginUseCase(current.email, current.password) }
    }

    private fun submitRegister(current: LoginUiState) {
        val useCase = registerUseCase ?: return
        val nameError = validateName(current.name)
        val emailError = if (LoginValidator.isValidEmail(current.email)) {
            null
        } else {
            LoginEmailError.INVALID
        }
        val passwordError = validatePassword(AuthMode.REGISTER, current.password)
        val confirmError = computeConfirmError(
            password = current.password,
            confirmPassword = current.confirmPassword,
            attemptedSubmit = true,
        )

        if (nameError != null || emailError != null || passwordError != null ||
            confirmError != null
        ) {
            val firstFocus = when {
                nameError != null -> LoginFocusTarget.NAME
                emailError != null -> LoginFocusTarget.EMAIL
                passwordError != null -> LoginFocusTarget.PASSWORD
                else -> LoginFocusTarget.CONFIRM_PASSWORD
            }
            _uiState.update { state ->
                state.copy(
                    attemptedSubmit = true,
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                    error = null,
                    focusTarget = firstFocus,
                )
            }
            return
        }

        performAuthCall { useCase(current.name, current.email, current.password) }
    }

    private fun performAuthCall(
        retryTarget: AuthRetryTarget = AuthRetryTarget.FORM,
        markFormAttempted: Boolean = true,
        call: suspend () -> LoginResult,
    ) {
        _uiState.update { state ->
            state.copy(
                attemptedSubmit = if (markFormAttempted) true else state.attemptedSubmit,
                nameError = if (markFormAttempted) null else state.nameError,
                emailError = if (markFormAttempted) null else state.emailError,
                passwordError = if (markFormAttempted) null else state.passwordError,
                confirmPasswordError = if (markFormAttempted) null else state.confirmPasswordError,
                isLoading = true,
                isSlowLoading = false,
                error = null,
                retryTarget = retryTarget,
                focusTarget = null,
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
                handleResult(call())
            } finally {
                slowTimer.cancel()
            }
        }
    }

    private fun handleResult(result: LoginResult) {
        when (result) {
            is LoginResult.Success -> {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isSlowLoading = false,
                        error = null,
                        retryTarget = AuthRetryTarget.FORM,
                    )
                }
            }

            is LoginResult.Failure -> applyFailure(result.error)
        }
    }

    private fun applyFailure(error: AuthError) {
        if (error is AuthError.ValidationError && error.fieldErrors.isNotEmpty()) {
            val hasNameError = error.fieldErrors.keys.any { it.equals("name", ignoreCase = true) }
            val hasEmailError = error.fieldErrors.keys.any { it.equals("email", ignoreCase = true) }
            val hasPasswordError = error.fieldErrors.keys.any {
                it.equals("password", ignoreCase = true)
            }
            if (hasNameError || hasEmailError || hasPasswordError) {
                val firstFocus = when {
                    hasNameError -> LoginFocusTarget.NAME
                    hasEmailError -> LoginFocusTarget.EMAIL
                    else -> LoginFocusTarget.PASSWORD
                }
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isSlowLoading = false,
                        nameError = if (hasNameError) LoginNameError.EMPTY else null,
                        emailError = if (hasEmailError) LoginEmailError.INVALID else null,
                        passwordError = if (hasPasswordError) {
                            if (state.mode == AuthMode.REGISTER) {
                                LoginPasswordError.TOO_SHORT
                            } else {
                                LoginPasswordError.EMPTY
                            }
                        } else {
                            null
                        },
                        error = null,
                        focusTarget = firstFocus,
                    )
                }
                return
            }
        }

        _uiState.update { state ->
            state.copy(isLoading = false, isSlowLoading = false, error = error)
        }
    }

    private fun validateName(name: String): LoginNameError? {
        val normalized = RegisterValidator.normalizeName(name)
        return when {
            normalized.isEmpty() -> LoginNameError.EMPTY
            normalized.length > RegisterValidator.MAX_NAME_LENGTH -> LoginNameError.TOO_LONG
            else -> null
        }
    }

    private fun validatePassword(mode: AuthMode, password: String): LoginPasswordError? =
        when (mode) {
            AuthMode.LOGIN -> if (LoginValidator.isValidPassword(password)) {
                null
            } else {
                LoginPasswordError.EMPTY
            }

            AuthMode.REGISTER -> if (RegisterValidator.isValidPassword(password)) {
                null
            } else {
                LoginPasswordError.TOO_SHORT
            }
        }

    private fun computeConfirmError(
        password: String,
        confirmPassword: String,
        attemptedSubmit: Boolean,
    ): LoginConfirmPasswordError? {
        if (!RegisterValidator.shouldShowPasswordMismatch(
                password,
                confirmPassword,
                attemptedSubmit,
            )
        ) {
            return null
        }
        return if (confirmPassword.isEmpty()) {
            LoginConfirmPasswordError.EMPTY
        } else {
            LoginConfirmPasswordError.MISMATCH
        }
    }

    companion object {
        // Mismo umbral provisional que docs/producto/wireframes/estados.md.
        const val SLOW_LOADING_DELAY_MILLIS = 8_000L
    }
}
