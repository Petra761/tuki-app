package bo.tuki.app.feature.accounts.domain

// Edita nombre, tipo e includeInTotal; el saldo inicial no se envía.
class UpdateAccountUseCase(private val accountsRepository: AccountsRepository) {
    suspend operator fun invoke(
        accountId: String,
        input: UpdateAccountInput,
    ): AccountsResult<Account> {
        val errors = AccountInputValidator.validateUpdate(input)
        if (errors.isNotEmpty()) {
            return AccountsResult.Failure(AccountsError.Validation(errors))
        }
        return accountsRepository.updateAccount(
            accountId = accountId,
            input = input.copy(name = AccountInputValidator.normalizeName(input.name)),
        )
    }
}
