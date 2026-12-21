package bo.tuki.app.feature.accounts.ui

import bo.tuki.app.feature.accounts.domain.AccountValidationError
import bo.tuki.app.feature.accounts.domain.AccountsError

// Errores de los formularios en forma de claves estables: la UI decide el texto y
// las pruebas pueden compararlos sin depender de recursos de Android.
enum class AccountNameError {
    REQUIRED,
    TOO_LONG,
    DUPLICATE,
}

enum class AccountFormError {
    VALIDATION,
    DUPLICATE_NAME,
    NOT_FOUND,
    NETWORK,
    SERVICE_UNAVAILABLE,
    UNKNOWN,
}

// El 401 lo cierra AuthInterceptor; aquí solo se traduce el resto de AccountsError.
internal fun AccountsError.toFormError(): AccountFormError = when (this) {
    is AccountsError.Validation -> AccountFormError.VALIDATION
    AccountsError.DuplicateName -> AccountFormError.DUPLICATE_NAME
    AccountsError.NotFound -> AccountFormError.NOT_FOUND
    AccountsError.Unauthorized -> AccountFormError.UNKNOWN
    AccountsError.Network -> AccountFormError.NETWORK
    AccountsError.ServiceUnavailable -> AccountFormError.SERVICE_UNAVAILABLE
    AccountsError.Unknown -> AccountFormError.UNKNOWN
}

internal fun String?.toAccountNameError(): AccountNameError? = when (this) {
    AccountValidationError.NAME_REQUIRED.name -> AccountNameError.REQUIRED
    AccountValidationError.NAME_TOO_LONG.name -> AccountNameError.TOO_LONG
    else -> null
}
