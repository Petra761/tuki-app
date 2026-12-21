package bo.tuki.app.feature.accounts.domain

// Lista solo las cuentas activas; el repositorio respeta el orden del backend.
class ListAccountsUseCase(private val accountsRepository: AccountsRepository) {
    suspend operator fun invoke(): AccountsResult<List<Account>> =
        accountsRepository.listAccounts()
}
