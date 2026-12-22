package bo.tuki.app.feature.accounts.domain

// Archivado lógico: la cuenta sale de la lista y del total, sin borrar movimientos.
class ArchiveAccountUseCase(private val accountsRepository: AccountsRepository) {
    suspend operator fun invoke(accountId: String): AccountsResult<Unit> =
        accountsRepository.archiveAccount(accountId)
}
