package bo.tuki.app.feature.accounts.domain

// Claves estables que la UI traduce a strings.xml.
enum class AccountValidationError {
    NAME_REQUIRED,
    NAME_TOO_LONG,
    AMOUNT_OUT_OF_RANGE,
}

// Validación previa al envío. El backend vuelve a validar; estos chequeos solo
// evitan peticiones innecesarias y permiten marcar el campo correcto.
object AccountInputValidator {
    const val NAME_MAX_LENGTH = 50

    fun normalizeName(raw: String): String = raw.trim()

    fun isValidName(raw: String): Boolean = normalizeName(raw).length in 1..NAME_MAX_LENGTH

    fun validateNew(input: NewAccountInput): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        val name = normalizeName(input.name)
        when {
            name.isEmpty() -> errors["name"] = AccountValidationError.NAME_REQUIRED.name

            name.length > NAME_MAX_LENGTH -> errors["name"] =
                AccountValidationError.NAME_TOO_LONG.name
        }
        if (input.initialBalanceCents !in -MoneyCents.MAX_CENTS..MoneyCents.MAX_CENTS) {
            errors["initialBalanceCents"] = AccountValidationError.AMOUNT_OUT_OF_RANGE.name
        }
        return errors
    }

    fun validateUpdate(input: UpdateAccountInput): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        val name = normalizeName(input.name)
        when {
            name.isEmpty() -> errors["name"] = AccountValidationError.NAME_REQUIRED.name

            name.length > NAME_MAX_LENGTH -> errors["name"] =
                AccountValidationError.NAME_TOO_LONG.name
        }
        return errors
    }
}
