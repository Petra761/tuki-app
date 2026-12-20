package bo.tuki.app.feature.auth.domain

// Reglas de validación del formulario de entrada (docs/producto/wireframes/acceso.md).
object LoginValidator {
    // Misma expresión que el prototipo: algo@algo.algo sin espacios.
    private val EMAIL_REGEX = Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""")

    // El teclado puede agregar un espacio al autocompletar.
    fun normalizeEmail(email: String): String = email.trim()

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(normalizeEmail(email))

    fun isValidPassword(password: String): Boolean = password.isNotEmpty()
}
