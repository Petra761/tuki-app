package bo.tuki.app.feature.auth.ui

import bo.tuki.app.feature.auth.domain.AuthError

enum class AuthMode {
    LOGIN,
    REGISTER,
}

enum class LoginNameError {
    EMPTY,
    TOO_LONG,
}

enum class LoginEmailError {
    INVALID,
}

enum class LoginPasswordError {
    EMPTY,
    TOO_SHORT,
}

enum class LoginConfirmPasswordError {
    EMPTY,
    MISMATCH,
}

enum class LoginFocusTarget {
    NAME,
    EMAIL,
    PASSWORD,
    CONFIRM_PASSWORD,
}

enum class AuthRetryTarget {
    FORM,
    GOOGLE,
    GITHUB,
}

data class LoginUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val isEmailValid: Boolean = false,
    val attemptedSubmit: Boolean = false,
    val nameError: LoginNameError? = null,
    val emailError: LoginEmailError? = null,
    val passwordError: LoginPasswordError? = null,
    val confirmPasswordError: LoginConfirmPasswordError? = null,
    val confirmPasswordMatches: Boolean = false,
    val isLoading: Boolean = false,
    val isSlowLoading: Boolean = false,
    val error: AuthError? = null,
    val retryTarget: AuthRetryTarget = AuthRetryTarget.FORM,
    val focusTarget: LoginFocusTarget? = null,
)
