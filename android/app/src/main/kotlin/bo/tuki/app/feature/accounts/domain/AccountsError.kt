package bo.tuki.app.feature.accounts.domain

// Errores traducidos desde ProblemDetails. Los textos visibles se eligen en la UI;
// aquí solo viajan códigos y claves de campo.
sealed interface AccountsError {
    // fieldErrors usa las claves del JSON del backend: name, kind,
    // initialBalanceCents o includeInTotal.
    data class Validation(val fieldErrors: Map<String, String> = emptyMap()) : AccountsError

    data object DuplicateName : AccountsError

    data object NotFound : AccountsError

    data object Unauthorized : AccountsError

    data object Network : AccountsError

    data object ServiceUnavailable : AccountsError

    data object Unknown : AccountsError
}

sealed interface AccountsResult<out T> {
    data class Success<T>(val value: T) : AccountsResult<T>

    data class Failure(val error: AccountsError) : AccountsResult<Nothing>
}
