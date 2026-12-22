package bo.tuki.app.feature.accounts.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun sampleAccount() = Account(
    id = "id-1",
    name = "Efectivo",
    kind = AccountKind.CASH,
    initialBalanceCents = 0L,
    balanceCents = 45_000L,
    includeInTotal = true,
    archived = false,
    createdAt = "2026-12-15T00:00:00Z",
)

class AccountsUseCasesTest {
    @Test
    fun `listar total y obtener delegan en el repositorio`() = runBlocking {
        val account = sampleAccount()
        val repository = FakeAccountsRepository().apply {
            listResult = AccountsResult.Success(listOf(account))
            totalResult = AccountsResult.Success(1_250L)
            getResult = AccountsResult.Success(account)
        }

        assertEquals(
            AccountsResult.Success(listOf(account)),
            ListAccountsUseCase(repository)(),
        )
        assertEquals(1_250L, (GetTotalBalanceUseCase(repository)() as AccountsResult.Success).value)
        assertEquals(AccountsResult.Success(account), GetAccountUseCase(repository)("id-1"))
        assertEquals("id-1", repository.receivedAccountId)
    }

    @Test
    fun `crear normaliza el nombre antes de delegar`() = runBlocking {
        val repository = FakeAccountsRepository()

        val result = CreateAccountUseCase(repository)(
            NewAccountInput("  Ahorro  ", AccountKind.CASH, 1_250L, true),
        )

        assertTrue(result is AccountsResult.Success)
        assertEquals("Ahorro", repository.receivedNewInput?.name)
        assertEquals(AccountKind.CASH, repository.receivedNewInput?.kind)
    }

    @Test
    fun `crear no llama al repositorio cuando falta el nombre`() = runBlocking {
        val repository = FakeAccountsRepository()

        val result = CreateAccountUseCase(repository)(
            NewAccountInput("   ", AccountKind.CASH, 0L, true),
        )

        assertEquals(
            AccountsResult.Failure(AccountsError.Validation(mapOf("name" to "NAME_REQUIRED"))),
            result,
        )
        assertNull(repository.receivedNewInput)
    }

    @Test
    fun `editar valida y no incluye saldo inicial`() = runBlocking {
        val repository = FakeAccountsRepository()

        val result = UpdateAccountUseCase(repository)(
            "id-1",
            UpdateAccountInput("  Tarjeta  ", AccountKind.CARD, false),
        )

        assertTrue(result is AccountsResult.Success)
        assertEquals("Tarjeta", repository.receivedUpdate?.second?.name)
        assertEquals(false, repository.receivedUpdate?.second?.includeInTotal)
    }

    @Test
    fun `archivar delega con el identificador recibido`() = runBlocking {
        val repository = FakeAccountsRepository()

        assertEquals(AccountsResult.Success(Unit), ArchiveAccountUseCase(repository)("id-9"))
        assertEquals("id-9", repository.receivedAccountId)
    }

    private class FakeAccountsRepository : AccountsRepository {
        var listResult: AccountsResult<List<Account>> = AccountsResult.Success(emptyList())
        var totalResult: AccountsResult<Long> = AccountsResult.Success(0L)
        var getResult: AccountsResult<Account> = AccountsResult.Success(sampleAccount())
        var createResult: AccountsResult<Account> = AccountsResult.Success(sampleAccount())
        var updateResult: AccountsResult<Account> = AccountsResult.Success(sampleAccount())
        var archiveResult: AccountsResult<Unit> = AccountsResult.Success(Unit)

        var receivedNewInput: NewAccountInput? = null
        var receivedUpdate: Pair<String, UpdateAccountInput>? = null
        var receivedAccountId: String? = null

        override suspend fun listAccounts(): AccountsResult<List<Account>> = listResult

        override suspend fun getTotalBalance(): AccountsResult<Long> = totalResult

        override suspend fun getAccount(accountId: String): AccountsResult<Account> {
            receivedAccountId = accountId
            return getResult
        }

        override suspend fun createAccount(input: NewAccountInput): AccountsResult<Account> {
            receivedNewInput = input
            return createResult
        }

        override suspend fun updateAccount(
            accountId: String,
            input: UpdateAccountInput,
        ): AccountsResult<Account> {
            receivedUpdate = accountId to input
            return updateResult
        }

        override suspend fun archiveAccount(accountId: String): AccountsResult<Unit> {
            receivedAccountId = accountId
            return archiveResult
        }
    }
}
