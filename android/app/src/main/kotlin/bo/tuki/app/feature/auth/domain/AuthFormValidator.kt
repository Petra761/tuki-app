package bo.tuki.app.feature.auth.domain

// Modo de la pantalla de acceso con correo (entrar o crear cuenta).
enum class AuthMode {
    LOGIN,
    REGISTER,
}

// Orden en que aparecen los campos en pantalla para mover el foco al primer error.
enum class AuthField {
    NAME,
    EMAIL,
    PASSWORD,
    CONFIRM_PASSWORD,
}

// Errores que puede mostrar la caja superior al botón principal.
enum class AuthBannerError {
    INVALID_CREDENTIALS,
    NO_CONNECTION,
    EMAIL_TAKEN,
}

// Reglas puras de validación del formulario de acceso, sin dependencias de Android.
object AuthFormValidator {
    const val MAX_NAME_LENGTH = 50
    const val MIN_PASSWORD_LENGTH = 8

    // Misma expresión que el prototipo: tolera espacios al inicio o al final.
    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun isValidName(name: String): Boolean = name.trim().isNotEmpty()

    fun isValidEmail(email: String): Boolean = emailRegex.matches(email.trim())

    fun isValidPassword(password: String, mode: AuthMode): Boolean = when (mode) {
        AuthMode.LOGIN -> password.isNotEmpty()
        AuthMode.REGISTER -> password.length >= MIN_PASSWORD_LENGTH
    }

    fun remainingPasswordChars(password: String): Int =
        (MIN_PASSWORD_LENGTH - password.length).coerceAtLeast(0)

    fun passwordsMatch(password: String, confirmPassword: String): Boolean =
        confirmPassword.isNotEmpty() && confirmPassword == password

    // Muestra el error al enviar o cuando el segundo campo ya tiene al menos el largo del primero.
    fun shouldShowConfirmMismatch(
        password: String,
        confirmPassword: String,
        submitted: Boolean,
    ): Boolean {
        if (passwordsMatch(password, confirmPassword)) return false
        return submitted ||
            (confirmPassword.isNotEmpty() && confirmPassword.length >= password.length)
    }

    // Devuelve el primer campo con error en el orden visual, o null si todo es válido.
    fun firstInvalidField(
        mode: AuthMode,
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): AuthField? = when {
        mode == AuthMode.REGISTER && !isValidName(name) -> AuthField.NAME
        !isValidEmail(email) -> AuthField.EMAIL
        !isValidPassword(password, mode) -> AuthField.PASSWORD
        mode == AuthMode.REGISTER && confirmPassword != password -> AuthField.CONFIRM_PASSWORD
        else -> null
    }
}
