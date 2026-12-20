package bo.tuki.app.feature.auth.ui

import androidx.lifecycle.ViewModel
import bo.tuki.app.feature.auth.domain.AuthBannerError
import bo.tuki.app.feature.auth.domain.AuthField
import bo.tuki.app.feature.auth.domain.AuthFormValidator
import bo.tuki.app.feature.auth.domain.AuthMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Mensajes informativos temporales mientras solo existe el diseño.
enum class AuthNotice {
    NONE,
    GOOGLE,
    GITHUB,
    RETRY,
}

data class EmailAuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val submitted: Boolean = false,
    val bannerError: AuthBannerError? = null,
    val notice: AuthNotice = AuthNotice.NONE,
) {
    val isRegister: Boolean get() = mode == AuthMode.REGISTER
    val isEmailValid: Boolean get() = AuthFormValidator.isValidEmail(email)
    val isPasswordValid: Boolean get() = AuthFormValidator.isValidPassword(password, mode)
    val isNameError: Boolean get() = submitted && isRegister && !AuthFormValidator.isValidName(name)
    val isEmailError: Boolean get() = submitted && !isEmailValid
    val isPasswordError: Boolean get() = submitted && !isPasswordValid
    val remainingPasswordChars: Int get() = AuthFormValidator.remainingPasswordChars(password)
    val passwordsMatch: Boolean
        get() = isRegister && AuthFormValidator.passwordsMatch(password, confirmPassword)
    val isConfirmPasswordError: Boolean
        get() = isRegister &&
            AuthFormValidator.shouldShowConfirmMismatch(password, confirmPassword, submitted)
}

// Estado del formulario de acceso con correo. En la fase 2 se conectará con el caso de uso real.
class EmailAuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(EmailAuthUiState())
    val uiState: StateFlow<EmailAuthUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        if (value.length <= AuthFormValidator.MAX_NAME_LENGTH) {
            _uiState.update { it.copy(name = value) }
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onSwitchMode(mode: AuthMode) {
        _uiState.update {
            it.copy(
                mode = mode,
                password = "",
                confirmPassword = "",
                passwordVisible = false,
                submitted = false,
                bannerError = null,
                notice = AuthNotice.NONE,
            )
        }
    }

    fun onProviderClick(provider: AuthNotice) {
        _uiState.update { it.copy(notice = provider) }
    }

    fun onRetryClick() {
        _uiState.update { it.copy(bannerError = null, notice = AuthNotice.RETRY) }
    }

    // Valida el formulario; devuelve el primer campo con error para darle foco, o null si es válido.
    fun onSubmit(): AuthField? {
        val current = _uiState.value
        val firstInvalid = AuthFormValidator.firstInvalidField(
            mode = current.mode,
            name = current.name,
            email = current.email,
            password = current.password,
            confirmPassword = current.confirmPassword,
        )
        _uiState.update {
            it.copy(
                submitted = true,
                bannerError = null,
                notice = AuthNotice.NONE,
            )
        }
        return firstInvalid
    }
}
