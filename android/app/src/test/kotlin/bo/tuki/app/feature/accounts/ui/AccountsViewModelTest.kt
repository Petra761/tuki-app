package bo.tuki.app.feature.accounts.ui

import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsRepository
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.GetTotalBalanceUseCase
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import bo.tuki.app.feature.accounts.domain.NewAccountInput
import bo.tuki.app.feature.accounts.domain.UpdateAccountInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountsViewModelTest {
    @Test
    fun `carga la lista y el balance total por separado`() = withViewModel(
        listHandler = { AccountsResult.Success(listOf(sampleAccount(), samplePerson())) },
        balanceHandler = { AccountsResult.Success(123_456L) },
    ) { vm ->
        val state = vm.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(2, state.accounts.size)
        assertEquals(123_456L, state.totalBalanceCents)
    }

    @Test
    fun `muestra error de red y vuelve a cargar al reintentar`() {
        var attempts = 0
        withViewModel(
            listHandler = {
                attempts += 1
                if (attempts == 1) {
                    AccountsResult.Failure(AccountsError.Network)
                } else {
                    AccountsResult.Success(listOf(sampleAccount()))
                }
            },
        ) { vm ->
            assertEquals(AccountsError.Network, vm.uiState.value.error)
            assertFalse(vm.uiState.value.isLoading)

            vm.retry()

            assertNull(vm.uiState.value.error)
            assertEquals(1, vm.uiState.value.accounts.size)
            assertEquals(2, attempts)
        }
    }

    @Test
    fun `volver a la pestaña trae los saldos nuevos`() {
        var balance = 1_000L
        withViewModel(
            listHandler = { AccountsResult.Success(listOf(sampleAccount())) },
            balanceHandler = { AccountsResult.Success(balance) },
        ) { vm ->
            balance = 400L
            vm.load()

            assertEquals(400L, vm.uiState.value.totalBalanceCents)
        }
    }

    @Test
    fun `todas las secciones empiezan abiertas y se pliegan`() = withViewModel { vm ->
        assertTrue(AccountKind.entries.all(vm.uiState.value::isExpanded))

        vm.onToggleSection(AccountKind.CASH)
        assertFalse(vm.uiState.value.isExpanded(AccountKind.CASH))
        assertTrue(vm.uiState.value.isExpanded(AccountKind.CARD))

        vm.onToggleSection(AccountKind.CASH)
        assertTrue(vm.uiState.value.isExpanded(AccountKind.CASH))
    }

    @Test
    fun `el estado filtra y suma cada categoria`() {
        val persona = samplePerson().copy(balanceCents = -5_000L)
        val state = AccountsUiState(
            accounts = listOf(sampleAccount(), sampleAccount().copy(id = "id-2"), persona),
        )

        assertEquals(2, state.accountsOf(AccountKind.CASH).size)
        assertEquals(90_000L, state.sumOf(AccountKind.CASH))
        assertEquals(1, state.accountsOf(AccountKind.PERSON).size)
        assertEquals(-5_000L, state.sumOf(AccountKind.PERSON))
        assertTrue(state.accountsOf(AccountKind.CARD).isEmpty())
    }

    private fun withViewModel(
        listHandler: () -> AccountsResult<List<Account>> = { AccountsResult.Success(emptyList()) },
        balanceHandler: () -> AccountsResult<Long> = { AccountsResult.Success(0L) },
        block: (AccountsViewModel) -> Unit,
    ) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val repository = FakeAccountsRepository(listHandler, balanceHandler)
            val vm = AccountsViewModel(
                listAccountsUseCase = ListAccountsUseCase(repository),
                getTotalBalanceUseCase = GetTotalBalanceUseCase(repository),
                coroutineScope = scope,
            )
            block(vm)
        } finally {
            scope.cancel()
        }
    }

    private class FakeAccountsRepository(
        private val listHandler: () -> AccountsResult<List<Account>>,
        private val balanceHandler: () -> AccountsResult<Long>,
    ) : AccountsRepository {
        override suspend fun listAccounts(): AccountsResult<List<Account>> = listHandler()

        override suspend fun getTotalBalance(): AccountsResult<Long> = balanceHandler()

        override suspend fun getAccount(accountId: String): AccountsResult<Account> =
            AccountsResult.Success(sampleAccount())

        override suspend fun createAccount(input: NewAccountInput): AccountsResult<Account> =
            AccountsResult.Success(sampleAccount())

        override suspend fun updateAccount(
            accountId: String,
            input: UpdateAccountInput,
        ): AccountsResult<Account> = AccountsResult.Success(sampleAccount())

        override suspend fun archiveAccount(accountId: String): AccountsResult<Unit> =
            AccountsResult.Success(Unit)
    }
}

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

private fun samplePerson() = Account(
    id = "id-3",
    name = "Ana",
    kind = AccountKind.PERSON,
    initialBalanceCents = 0L,
    balanceCents = 2_000L,
    includeInTotal = true,
    archived = false,
    createdAt = "2026-12-15T00:00:00Z",
)
