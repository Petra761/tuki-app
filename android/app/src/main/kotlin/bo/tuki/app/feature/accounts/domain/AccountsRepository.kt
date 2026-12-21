package bo.tuki.app.feature.accounts.domain

// Datos que la persona escribe en el formulario. El saldo inicial no se envía al editar.
data class NewAccountInput(
    val name: String,
    val kind: AccountKind,
    val initialBalanceCents: Long,
    val includeInTotal: Boolean,
)

data class UpdateAccountInput(
    val name: String,
    val kind: AccountKind,
    val includeInTotal: Boolean,
)

// Contrato de datos de la feature. La implementación usa Retrofit; las pruebas usan un fake.
interface AccountsRepository {
    suspend fun listAccounts(): AccountsResult<List<Account>>

    suspend fun getTotalBalance(): AccountsResult<Long>

    suspend fun getAccount(accountId: String): AccountsResult<Account>

    suspend fun createAccount(input: NewAccountInput): AccountsResult<Account>

    suspend fun updateAccount(accountId: String, input: UpdateAccountInput): AccountsResult<Account>

    suspend fun archiveAccount(accountId: String): AccountsResult<Unit>
}
