package bo.tuki.app.feature.accounts.ui

import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsRepository
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.CreateAccountUseCase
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

class NewAccountViewModelTest {
    @Test
    fun `la categoria inicial y el includeInTotal por defecto`() {
        withViewModel { vm ->
            assertEquals(AccountKind.CASH, vm.uiState.value.kind)
            assertTrue(vm.uiState.value.includeInTotal)

            vm.setInitialKind(AccountKind.PERSON)

            assertEquals(AccountKind.PERSON, vm.uiState.value.kind)
        }
    }

    @Test
    fun `el monto se normaliza a coma y se convierte a centavos`() {
        var sent: NewAccountInput? = null
        withViewModel(
            createHandler = {
                sent = it
                AccountsResult.Success(sampleAccount())
            },
        ) { vm ->
            vm.onNameChanged("Efectivo")
            vm.onAmountChanged("123.45")
            vm.onDirectionChanged(false)
            vm.onIncludeInTotalChanged(false)
            vm.onSave()

            assertEquals("123,45", vm.uiState.value.amountText)
            assertFalse(vm.uiState.value.isPositive)
            assertEquals(
                NewAccountInput(
                    name = "Efectivo",
                    kind = AccountKind.CASH,
                    initialBalanceCents = -12_345L,
                    includeInTotal = false,
                ),
                sent,
            )
            assertTrue(vm.uiState.value.saved)
        }
    }

    @Test
    fun `un monto mayor al maximo no se envia`() {
        var called = false
        withViewModel(createHandler = {
            called = true
            AccountsResult.Success(sampleAccount())
        }) { vm ->
            vm.onNameChanged("Efectivo")
            vm.onAmountChanged("9999999999,99")

            assertTrue(vm.uiState.value.amountExceedsMax)
            assertFalse(vm.uiState.value.canSave)

            vm.onSave()

            assertFalse(called)
            assertTrue(vm.uiState.value.attemptedSave)
        }
    }

    @Test
    fun `sin nombre muestra el error junto al campo y no llama al caso de uso`() {
        var called = false
        withViewModel(createHandler = {
            called = true
            AccountsResult.Success(sampleAccount())
        }) { vm ->
            vm.onSave()

            assertEquals(AccountNameError.REQUIRED, vm.uiState.value.nameError)
            assertFalse(called)
        }
    }

    @Test
    fun `el backend marca el nombre repetido junto al campo`() {
        withViewModel(
            createHandler = { AccountsResult.Failure(AccountsError.DuplicateName) },
        ) { vm ->
            vm.onNameChanged("Efectivo")
            vm.onSave()

            assertEquals(AccountNameError.DUPLICATE, vm.uiState.value.nameError)
            assertEquals(AccountFormError.DUPLICATE_NAME, vm.uiState.value.saveError)
            assertFalse(vm.uiState.value.isSaving)
        }
    }

    @Test
    fun `el error de red se muestra y se limpia al escribir`() {
        withViewModel(
            createHandler = { AccountsResult.Failure(AccountsError.Network) },
        ) { vm ->
            vm.onNameChanged("Efectivo")
            vm.onSave()

            assertEquals(AccountFormError.NETWORK, vm.uiState.value.saveError)

            vm.onNameChanged("Ahorro")

            assertNull(vm.uiState.value.saveError)
        }
    }

    private fun withViewModel(
        slowSaveDelayMs: Long = 8_000L,
        createHandler: (NewAccountInput) -> AccountsResult<Account> = {
            AccountsResult.Success(sampleAccount())
        },
        block: (NewAccountViewModel) -> Unit,
    ) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val repository = FakeAccountsRepository(createHandler)
            val vm = NewAccountViewModel(
                createAccountUseCase = CreateAccountUseCase(repository),
                coroutineScope = scope,
                slowSaveDelayMs = slowSaveDelayMs,
            )
            block(vm)
        } finally {
            scope.cancel()
        }
    }

    private class FakeAccountsRepository(
        private val createHandler: (NewAccountInput) -> AccountsResult<Account>,
    ) : AccountsRepository {
        override suspend fun listAccounts(): AccountsResult<List<Account>> =
            AccountsResult.Success(emptyList())

        override suspend fun getTotalBalance(): AccountsResult<Long> = AccountsResult.Success(0L)

        override suspend fun getAccount(accountId: String): AccountsResult<Account> =
            AccountsResult.Success(sampleAccount())

        override suspend fun createAccount(input: NewAccountInput): AccountsResult<Account> =
            createHandler(input)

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
