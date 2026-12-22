package bo.tuki.app.feature.movements.data

import android.app.Application
import bo.tuki.app.core.offline.AccountEntity
import bo.tuki.app.core.offline.CategoryEntity
import bo.tuki.app.core.offline.TukiDatabase
import bo.tuki.app.core.offline.inMemoryDatabase
import bo.tuki.app.core.offline.queuedOperations
import bo.tuki.app.core.offline.testCoordinator
import bo.tuki.app.feature.accounts.data.OfflineFirstAccounts
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.movements.domain.MAX_MOVEMENT_CENTS
import bo.tuki.app.feature.movements.domain.MovementError
import bo.tuki.app.feature.movements.domain.MovementInput
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.SaveMovementResult
import bo.tuki.app.feature.movements.domain.SaveMovementUseCase
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class OfflineFirstMovementsTest {
    private val today = LocalDate.of(2026, 12, 22)
    private lateinit var database: TukiDatabase
    private lateinit var repository: OfflineFirstMovements
    private lateinit var save: SaveMovementUseCase

    @Before
    fun setUp() = runBlocking {
        database = inMemoryDatabase()
        repository = OfflineFirstMovements(
            movementDao = database.movementDao(),
            accountDao = database.accountDao(),
            categoryDao = database.categoryDao(),
            syncCoordinator = testCoordinator(database, online = false),
        )
        save = SaveMovementUseCase(repository, today = { today })
        database.accountDao().upsertAll(
            listOf(
                AccountEntity("a1", "Efectivo", "cash", 10_000L, true, false, "2026-12-01"),
                AccountEntity("a2", "Banco", "card", 0L, true, false, "2026-12-01"),
                AccountEntity("a3", "Vieja", "card", 0L, true, true, "2026-12-01"),
            ),
        )
        database.categoryDao().upsertAll(
            listOf(
                CategoryEntity("c1", "Comida", "expense", "soup", 0),
                CategoryEntity("c2", "Sueldo", "income", "cash", 0),
            ),
        )
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun `registrar sin conexion guarda, encola y actualiza el saldo`() = runBlocking {
        val result = save(input(cents = 2_550, note = "  Almuerzo "))

        val saved = result as SaveMovementResult.Saved
        val movement = observeDecember().single()
        assertEquals(saved.id, movement.id)
        assertEquals("Almuerzo", movement.note)
        assertEquals("Comida" to "Efectivo", movement.categoryName to movement.accountName)

        val queued = database.queuedOperations().single()
        assertEquals("movement" to "create", queued.entityType to queued.action)
        assertEquals(saved.id, queued.entityId)
        assertEquals("expense", queued.type)
        assertEquals(2_550L, queued.amountCents)
        assertEquals("2026-12-22", queued.date)
        assertEquals("a1" to "c1", queued.accountId to queued.categoryId)

        assertEquals(7_450L, balanceOf("a1"))
    }

    @Test
    fun `rechaza lo que el backend no aceptaria y no guarda nada`() = runBlocking {
        val cases = mapOf(
            input(cents = 0) to MovementError.INVALID_AMOUNT,
            input(cents = MAX_MOVEMENT_CENTS + 1) to MovementError.INVALID_AMOUNT,
            input(note = "x".repeat(101)) to MovementError.NOTE_TOO_LONG,
            input(date = today.plusDays(1)) to MovementError.FUTURE_DATE,
            input(accountId = "a3") to MovementError.ACCOUNT_NOT_AVAILABLE,
            input(categoryId = "c2") to MovementError.CATEGORY_NOT_AVAILABLE,
        )

        cases.forEach { (input, error) ->
            assertEquals(SaveMovementResult.Rejected(error), save(input))
        }
        assertTrue(observeDecember().isEmpty())
        assertTrue(database.queuedOperations().isEmpty())
    }

    @Test
    fun `filtra por rango y cuenta, y oculta los de cuentas archivadas`() = runBlocking {
        save(input(date = today))
        save(input(date = today.minusDays(3), accountId = "a2"))
        save(input(date = LocalDate.of(2026, 11, 30)))

        assertEquals(listOf(22, 19), observeDecember().map { it.date.dayOfMonth })
        assertEquals(listOf("a2"), observeDecember("a2").map { it.accountId })

        val banco = checkNotNull(database.accountDao().findById("a2"))
        database.accountDao().upsert(banco.copy(archived = true))
        assertEquals(listOf("a1"), observeDecember().map { it.accountId })
        assertEquals(1, observeDecember("a2").size)
    }

    @Test
    fun `editar corrige el saldo de las dos cuentas y encola el cambio`() = runBlocking {
        val id = (save(input(cents = 2_500, note = "Taxi")) as SaveMovementResult.Saved).id
        val createdAt = database.movementDao().findById(id)?.createdAt

        val result = save(input(cents = 4_000, date = today.minusDays(2), accountId = "a2"), id)

        assertEquals(SaveMovementResult.Saved(id), result)
        val movement = observeDecember().single()
        assertEquals("Banco" to 4_000L, movement.accountName to movement.amountCents)
        assertEquals(today.minusDays(2) to null, movement.date to movement.note)
        assertEquals(createdAt, database.movementDao().findById(id)?.createdAt)
        assertEquals(10_000L to -4_000L, balanceOf("a1") to balanceOf("a2"))

        val queued = database.queuedOperations().last()
        assertEquals("update" to id, queued.action to queued.entityId)
        assertEquals("a2" to 4_000L, queued.accountId to queued.amountCents)
        assertEquals("2026-12-20" to null, queued.date to queued.note)
    }

    @Test
    fun `editar sin cambios no deja un pendiente de mas`() = runBlocking {
        val id = (save(input()) as SaveMovementResult.Saved).id
        save(input(), id)
        assertEquals(listOf("create"), database.queuedOperations().map { it.action })
    }

    @Test
    fun `editar rechaza lo invalido y lo que ya no existe`() = runBlocking {
        val id = (save(input()) as SaveMovementResult.Saved).id
        val cases = mapOf(
            input(cents = 0) to MovementError.INVALID_AMOUNT,
            input(accountId = "a3") to MovementError.ACCOUNT_NOT_AVAILABLE,
            input(categoryId = "c2") to MovementError.CATEGORY_NOT_AVAILABLE,
        )
        cases.forEach { (input, error) ->
            assertEquals(SaveMovementResult.Rejected(error), save(input, id))
        }
        assertEquals(
            SaveMovementResult.Rejected(MovementError.NOT_FOUND),
            save(input(), "otro"),
        )
        assertEquals(1, database.queuedOperations().size)
    }

    @Test
    fun `eliminar devuelve el saldo y encola el borrado una sola vez`() = runBlocking {
        val id = (save(input(cents = 2_500)) as SaveMovementResult.Saved).id

        repository.delete(id)
        repository.delete(id)

        assertNull(repository.observeById(id).first())
        assertEquals(10_000L, balanceOf("a1"))
        val queued = database.queuedOperations()
        assertEquals(listOf("create", "delete"), queued.map { it.action })
        assertEquals(id, queued.last().entityId)
    }

    private suspend fun balanceOf(accountId: String): Long {
        val accounts = OfflineFirstAccounts(
            database.accountDao(),
            database.movementDao(),
            testCoordinator(database, online = false),
        ).listAccounts() as AccountsResult.Success
        return accounts.value.first { it.id == accountId }.balanceCents
    }

    private suspend fun observeDecember(accountId: String? = null) =
        repository.observe(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), accountId).first()

    private fun input(
        cents: Long = 1_000,
        date: LocalDate = today,
        note: String? = null,
        accountId: String = "a1",
        categoryId: String = "c1",
    ) = MovementInput(MovementType.EXPENSE, cents, date, note, accountId, categoryId)
}
