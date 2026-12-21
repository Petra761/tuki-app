package bo.tuki.app.feature.accounts.domain

// El balance total lo calcula el backend: excluye archivadas y cuentas fuera del total.
class GetTotalBalanceUseCase(private val accountsRepository: AccountsRepository) {
    suspend operator fun invoke(): AccountsResult<Long> =
        accountsRepository.getTotalBalance()
}
