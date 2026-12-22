package bo.tuki.app.feature.movements.ui

import bo.tuki.app.feature.movements.domain.DeletedMovement
import bo.tuki.app.feature.movements.domain.Movement
import bo.tuki.app.feature.movements.domain.MovementInput
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.MovementsRepository
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MovementDetailViewModelTest {
    private val stored = MutableStateFlow<Movement?>(movement(amountCents = 1_000L))
    private var deleteFails = false

    @Test
    fun `al volver de editar muestra lo nuevo`() {
        val vm = viewModel()
        assertEquals(1_000L, vm.uiState.value.movement?.amountCents)

        stored.value = movement(amountCents = 2_000L)
        assertEquals(2_000L, vm.uiState.value.movement?.amountCents)
    }

    @Test
    fun `uno que no existe se muestra como no encontrado`() {
        stored.value = null
        assertTrue(viewModel().uiState.value.isNotFound)
    }

    @Test
    fun `eliminar cierra sin pasar por no encontrado`() {
        val vm = viewModel()
        vm.onDelete()

        assertTrue(vm.uiState.value.isDeleted)
        assertFalse(vm.uiState.value.isNotFound)
    }

    @Test
    fun `si no se puede eliminar lo dice y deja reintentar`() {
        deleteFails = true
        val vm = viewModel()
        vm.onDelete()
        assertTrue(vm.uiState.value.deleteFailed)
        assertFalse(vm.uiState.value.isDeleted)

        deleteFails = false
        vm.onDelete()
        assertTrue(vm.uiState.value.isDeleted)
    }

    private fun viewModel() = MovementDetailViewModel(
        movementId = "m1",
        repository = FakeMovements(),
        today = LocalDate.of(2026, 12, 22),
        coroutineScope = CoroutineScope(Dispatchers.Unconfined),
    )

    private fun movement(amountCents: Long) = Movement(
        id = "m1",
        type = MovementType.EXPENSE,
        amountCents = amountCents,
        date = LocalDate.of(2026, 12, 20),
        note = null,
        accountId = "a1",
        accountName = "Efectivo",
        categoryId = "c1",
        categoryName = "Comida",
        categoryIcon = "soup",
    )

    private inner class FakeMovements : MovementsRepository {
        override fun observe(from: LocalDate, to: LocalDate, accountId: String?) =
            error("No se usa")

        override fun observeById(id: String): Flow<Movement?> = stored

        override suspend fun create(input: MovementInput) = error("No se usa")

        override suspend fun update(id: String, input: MovementInput) = error("No se usa")

        override suspend fun delete(id: String): DeletedMovement? {
            check(!deleteFails) { "Falla de la prueba" }
            stored.value = null
            return null
        }

        override suspend fun undoDelete(deleted: DeletedMovement) = error("No se usa")
    }
}
