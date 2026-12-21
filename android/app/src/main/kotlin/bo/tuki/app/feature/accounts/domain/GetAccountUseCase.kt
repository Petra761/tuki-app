package bo.tuki.app.feature.accounts.domain

// Obtiene una cuenta por id, también si está archivada, para abrir su formulario.
class GetAccountUseCase(private val accountsRepository: AccountsRepository) {
    suspend operator fun invoke(accountId: String): AccountsResult<Account> =
        accountsRepository.getAccount(accountId)
}
