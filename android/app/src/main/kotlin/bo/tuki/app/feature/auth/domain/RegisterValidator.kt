package bo.tuki.app.feature.auth.domain

// Reglas de validación para crear cuenta (docs/producto/wireframes/acceso.md y contrato).
object RegisterValidator {
    const val MAX_NAME_LENGTH = 50
    const val MIN_PASSWORD_LENGTH = 8

    fun normalizeName(name: String): String = name.trim()

    fun isValidName(name: String): Boolean {
        val normalized = normalizeName(name)
        return normalized.isNotEmpty() && normalized.length <= MAX_NAME_LENGTH
    }

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH

    fun missingPasswordChars(password: String): Int =
        (MIN_PASSWORD_LENGTH - password.length).coerceAtLeast(0)

    fun passwordsMatch(password: String, confirmPassword: String): Boolean =
        confirmPassword.isNotEmpty() && password == confirmPassword

    // Muestra el aviso al enviar, o cuando la confirmación ya alcanzó el largo de la clave.
    fun shouldShowPasswordMismatch(
        password: String,
        confirmPassword: String,
        attemptedSubmit: Boolean,
    ): Boolean {
        if (passwordsMatch(password, confirmPassword)) return false
        return attemptedSubmit ||
            (confirmPassword.isNotEmpty() && confirmPassword.length >= password.length)
    }
}
