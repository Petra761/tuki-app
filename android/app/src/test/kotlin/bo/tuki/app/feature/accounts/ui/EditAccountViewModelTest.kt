package bo.tuki.app.feature.accounts.ui

import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsRepository
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.ArchiveAccountUseCase
import bo.tuki.app.feature.accounts.domain.GetAccountUseCase
import bo.tuki.app.feature.accounts.domain.NewAccountInput
import bo.tuki.app.feature.accounts.domain.UpdateAccountInput
import bo.tuki.app.feature.accounts.domain.UpdateAccountUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EditAccountViewModelTest {
    @Test
    fun `carga la cuenta y muestra el saldo sin enviarlo en el guardado`() {
        var sent: UpdateAccountInput? = null
        withViewModel(
            updateHandler = {
                sent = it
                AccountsResult.Success(sampleAccount().copy(name = it.name, kind = it.kind))
            },
        ) { vm ->
            vm.load("id-1")

            assertFalse(vm.uiState.value.isLoading)
            assertEquals("Efectivo", vm.uiState.value.name)
            assertEquals(45_000L, vm.uiState.value.balanceCents)

            vm.onNameChanged("Ahorro")
            vm.onKindChanged(AccountKind.CARD)
            vm.onIncludeInTotalChanged(false)
            vm.onSave()

            assertEquals(
                UpdateAccountInput(
                    name = "Ahorro",
                    kind = AccountKind.CARD,
                    includeInTotal = false,
                ),
                sent,
            )
            assertTrue(vm.uiState.value.saved)
        }
    }

    @Test
    fun `cerrar sin cambios permite salir y con cambios pide confirmacion`() {
        withViewModel { vm ->
            vm.load("id-1")

            assertTrue(vm.onCloseRequested())
            assertFalse(vm.uiState.value.showDiscardDialog)

            vm.onNameChanged("Ahorro")

            assertFalse(vm.onCloseRequested())
            assertTrue(vm.uiState.value.showDiscardDialog)

            vm.dismissDiscardDialog()
            assertFalse(vm.uiState.value.showDiscardDialog)

            assertFalse(vm.onCloseRequested())
            assertTrue(vm.uiState.value.showDiscardDialog)

            vm.confirmDiscard()
            assertTrue(vm.uiState.value.discarded)
            assertFalse(vm.uiState.value.showDiscardDialog)
        }
    }

    @Test
    fun `una cuenta archivada no muestra la accion de archivar`() {
        withViewModel(
            getHandler = { AccountsResult.Success(sampleAccount().copy(archived = true)) },
        ) { vm ->
            vm.load("id-1")

            assertTrue(vm.uiState.value.archived)
        }
    }

    @Test
    fun `archivar pide confirmacion y actualiza el estado`() {
        var archivedId: String? = null
        withViewModel(
            archiveHandler = {
                archivedId = it
                AccountsResult.Success(Unit)
            },
        ) { vm ->
            vm.load("id-1")

            vm.requestArchive()
            assertTrue(vm.uiState.value.showArchiveDialog)

            vm.confirmArchive()

            assertEquals("id-1", archivedId)
            assertTrue(vm.uiState.value.archivedResult)
            assertFalse(vm.uiState.value.showArchiveDialog)
        }
    }

    @Test
    fun `not_found al cargar muestra el error`() {
        withViewModel(
            getHandler = { AccountsResult.Failure(AccountsError.NotFound) },
        ) { vm ->
            vm.load("id-1")

            assertEquals(AccountFormError.NOT_FOUND, vm.uiState.value.loadError)
            assertFalse(vm.uiState.value.isLoading)
        }
    }

    @Test
    fun `duplicate_name y validation aparecen en el nombre`() {
        withViewModel(
            updateHandler = { AccountsResult.Failure(AccountsError.DuplicateName) },
        ) { vm ->
            vm.load("id-1")
            vm.onNameChanged("Otro")
            vm.onSave()

            assertEquals(AccountNameError.DUPLICATE, vm.uiState.value.nameError)
            assertEquals(AccountFormError.DUPLICATE_NAME, vm.uiState.value.saveError)
        }

        withViewModel(
            updateHandler = {
                AccountsResult.Failure(
                    AccountsError.Validation(mapOf("name" to "NAME_REQUIRED")),
                )
            },
        ) { vm ->
            vm.load("id-1")
            vm.onNameChanged("Otro")
            vm.onSave()

            assertEquals(AccountNameError.REQUIRED, vm.uiState.value.nameError)
            assertEquals(AccountFormError.VALIDATION, vm.uiState.value.saveError)
        }
    }

    @Test
    fun `sin nombre no se guarda y muestra el error local`() {
        var called = false
        withViewModel(updateHandler = {
            called = true
            AccountsResult.Success(sampleAccount())
        }) { vm ->
            vm.load("id-1")
            vm.onNameChanged("")
            vm.onSave()

            assertEquals(AccountNameError.REQUIRED, vm.uiState.value.nameError)
            assertFalse(called)
        }
    }

    @Test
    fun `el error de guardado se limpia al corregir`() {
        withViewModel(
            updateHandler = { AccountsResult.Failure(AccountsError.Network) },
        ) { vm ->
            vm.load("id-1")
            vm.onNameChanged("Ahorro")
            vm.onSave()

            assertEquals(AccountFormError.NETWORK, vm.uiState.value.saveError)

            vm.onNameChanged("Ahorro 2")

            assertNull(vm.uiState.value.saveError)
        }
    }

    private fun withViewModel(
        getHandler: (
            String,
        ) -> AccountsResult<Account> = { AccountsResult.Success(sampleAccount()) },
        updateHandler: (UpdateAccountInput) -> AccountsResult<Account> = {
            AccountsResult.Success(sampleAccount())
        },
        archiveHandler: (String) -> AccountsResult<Unit> = { AccountsResult.Success(Unit) },
        block: (EditAccountViewModel) -> Unit,
    ) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val repository = FakeAccountsRepository(getHandler, updateHandler, archiveHandler)
            val vm = EditAccountViewModel(
                getAccountUseCase = GetAccountUseCase(repository),
                updateAccountUseCase = UpdateAccountUseCase(repository),
                archiveAccountUseCase = ArchiveAccountUseCase(repository),
                coroutineScope = scope,
            )
            block(vm)
        } finally {
            scope.cancel()
        }
    }

    private class FakeAccountsRepository(
        private val getHandler: (String) -> AccountsResult<Account>,
        private val updateHandler: (UpdateAccountInput) -> AccountsResult<Account>,
        private val archiveHandler: (String) -> AccountsResult<Unit>,
    ) : AccountsRepository {
        override suspend fun listAccounts(): AccountsResult<List<Account>> =
            AccountsResult.Success(emptyList())

        override suspend fun getTotalBalance(): AccountsResult<Long> = AccountsResult.Success(0L)

        override suspend fun getAccount(accountId: String): AccountsResult<Account> =
            getHandler(accountId)

        override suspend fun createAccount(input: NewAccountInput): AccountsResult<Account> =
            AccountsResult.Success(sampleAccount())

        override suspend fun updateAccount(
            accountId: String,
            input: UpdateAccountInput,
        ): AccountsResult<Account> = updateHandler(input)

        override suspend fun archiveAccount(accountId: String): AccountsResult<Unit> =
            archiveHandler(accountId)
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
