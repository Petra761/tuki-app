package bo.tuki.app.feature.movements.ui

import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsRepository
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import bo.tuki.app.feature.accounts.domain.NewAccountInput
import bo.tuki.app.feature.accounts.domain.UpdateAccountInput
import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.categories.domain.CategoryDraft
import bo.tuki.app.feature.categories.domain.CategoryRepository
import bo.tuki.app.feature.categories.domain.ManageCategories
import bo.tuki.app.feature.movements.domain.Movement
import bo.tuki.app.feature.movements.domain.MovementError
import bo.tuki.app.feature.movements.domain.MovementInput
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.MovementsRepository
import bo.tuki.app.feature.movements.domain.RegisterMovementUseCase
import bo.tuki.app.feature.movements.domain.SaveMovementResult
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MovementFormViewModelTest {
    private val today = LocalDate.of(2026, 12, 22)
    private val saved = mutableListOf<MovementInput>()

    @Test
    fun `empieza con efectivo y la fecha de hoy, sin nada que descartar`() {
        val state = viewModel().uiState.value

        assertEquals("cash", state.accountId)
        assertEquals(today, state.date)
        assertEquals(listOf("food"), state.categories.map { it.id })
        assertFalse(state.hasContent)
    }

    @Test
    fun `muestra como quedara el saldo y el reembolso invierte el signo`() {
        val vm = viewModel()
        vm.type("25,5")
        assertEquals(7_450L, vm.uiState.value.balanceAfterCents)

        vm.onRefundToggled()
        assertEquals(12_550L, vm.uiState.value.balanceAfterCents)
        assertEquals(-2_550L, vm.uiState.value.amountCents)
    }

    @Test
    fun `guardar incompleto dice que falta y no guarda`() {
        val vm = viewModel()
        vm.onSave()
        assertEquals(MissingField.AMOUNT, vm.uiState.value.missing)

        vm.type("5")
        assertNull(vm.uiState.value.missing)
        vm.onSave()
        assertEquals(MissingField.CATEGORY, vm.uiState.value.missing)
        assertTrue(saved.isEmpty())
    }

    @Test
    fun `cambiar de tipo borra la categoria y el reembolso`() {
        val vm = viewModel()
        vm.type("5")
        vm.onCategorySelected("food")
        vm.onRefundToggled()

        vm.onTypeChanged(MovementType.INCOME)

        val state = vm.uiState.value
        assertNull(state.categoryId)
        assertFalse(state.isRefund)
        assertEquals(500L, state.amount.cents)
        assertEquals(listOf("salary"), state.categories.map { it.id })
    }

    @Test
    fun `guarda lo elegido una sola vez`() {
        val vm = viewModel()
        vm.type("12")
        vm.onCategorySelected("food")
        vm.onAccountSelected("bank")
        vm.onDateSelected(today.minusDays(1))
        vm.onDateSelected(today.plusDays(1))
        vm.onNoteChanged("Taxi")

        vm.onSave()
        vm.onSave()

        assertTrue(vm.uiState.value.isSaved)
        assertEquals(
            MovementInput(
                MovementType.EXPENSE,
                1_200L,
                today.minusDays(1),
                "Taxi",
                "bank",
                "food",
            ),
            saved.single(),
        )
    }

    @Test
    fun `si no se puede guardar lo dice y deja seguir editando`() {
        val vm = viewModel(
            result = SaveMovementResult.Rejected(MovementError.ACCOUNT_NOT_AVAILABLE),
        )
        vm.type("12")
        vm.onCategorySelected("food")
        vm.onSave()

        assertEquals(MovementError.ACCOUNT_NOT_AVAILABLE, vm.uiState.value.error)
        assertFalse(vm.uiState.value.isSaved)
        assertFalse(vm.uiState.value.isSaving)
    }

    @Test
    fun `si no cargan las cuentas avisa`() {
        val vm = viewModel(accounts = AccountsResult.Failure(AccountsError.Network))
        assertTrue(vm.uiState.value.loadFailed)
    }

    private fun MovementFormViewModel.type(keys: String) = keys.forEach { key ->
        onAmountChanged { if (key == ',') it.comma() else it.digit(key.digitToInt()) }
    }

    private fun viewModel(
        accounts: AccountsResult<List<Account>> = AccountsResult.Success(
            listOf(account("bank", AccountKind.CARD), account("cash", AccountKind.CASH)),
        ),
        result: SaveMovementResult = SaveMovementResult.Saved("m1"),
    ) = MovementFormViewModel(
        typeName = MovementType.EXPENSE.name,
        listAccounts = ListAccountsUseCase(FakeAccounts(accounts)),
        manageCategories = ManageCategories(FakeCategories),
        registerMovement = RegisterMovementUseCase(FakeMovements(result), today = { today }),
        today = today,
        coroutineScope = CoroutineScope(Dispatchers.Unconfined),
    )

    private fun account(id: String, kind: AccountKind) =
        Account(id, id, kind, 0L, 10_000L, true, false, "2026-12-01")

    private inner class FakeMovements(private val result: SaveMovementResult) :
        MovementsRepository {
        override fun observe(
            from: LocalDate,
            to: LocalDate,
            accountId: String?,
        ): Flow<List<Movement>> = emptyFlow()

        override suspend fun create(input: MovementInput): SaveMovementResult {
            saved += input
            return result
        }
    }

    private object FakeCategories : CategoryRepository {
        override suspend fun list() = listOf(
            Category("food", "Comida", MovementType.EXPENSE, "soup", 0),
            Category("salary", "Sueldo", MovementType.INCOME, "cash", 0),
        )

        override suspend fun save(draft: CategoryDraft): Category = error("No se usa")

        override suspend fun delete(id: String) = error("No se usa")
    }

    private class FakeAccounts(private val accounts: AccountsResult<List<Account>>) :
        AccountsRepository {
        override suspend fun listAccounts() = accounts

        override suspend fun getTotalBalance() = error("No se usa")

        override suspend fun getAccount(accountId: String) = error("No se usa")

        override suspend fun createAccount(input: NewAccountInput) = error("No se usa")

        override suspend fun updateAccount(accountId: String, input: UpdateAccountInput) =
            error("No se usa")

        override suspend fun archiveAccount(accountId: String) = error("No se usa")
    }
}
