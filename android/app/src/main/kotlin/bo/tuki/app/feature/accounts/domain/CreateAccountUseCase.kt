package bo.tuki.app.feature.accounts.domain

// Normaliza y valida antes de crear. El backend vuelve a validar y detecta duplicados.
class CreateAccountUseCase(private val accountsRepository: AccountsRepository) {
    suspend operator fun invoke(input: NewAccountInput): AccountsResult<Account> {
        val errors = AccountInputValidator.validateNew(input)
        if (errors.isNotEmpty()) {
            return AccountsResult.Failure(AccountsError.Validation(errors))
        }
        return accountsRepository.createAccount(
            input.copy(name = AccountInputValidator.normalizeName(input.name)),
        )
    }
}
