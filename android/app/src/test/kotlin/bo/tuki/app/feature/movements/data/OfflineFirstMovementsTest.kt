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
import bo.tuki.app.feature.movements.domain.RegisterMovementUseCase
import bo.tuki.app.feature.movements.domain.SaveMovementResult
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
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
    private lateinit var register: RegisterMovementUseCase

    @Before
    fun setUp() = runBlocking {
        database = inMemoryDatabase()
        repository = OfflineFirstMovements(
            movementDao = database.movementDao(),
            accountDao = database.accountDao(),
            categoryDao = database.categoryDao(),
            syncCoordinator = testCoordinator(database, online = false),
        )
        register = RegisterMovementUseCase(repository, today = { today })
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
        val result = register(input(cents = 2_550, note = "  Almuerzo "))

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

        val accounts = OfflineFirstAccounts(
            database.accountDao(),
            database.movementDao(),
            testCoordinator(database, online = false),
        ).listAccounts() as AccountsResult.Success
        assertEquals(7_450L, accounts.value.first { it.id == "a1" }.balanceCents)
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
            assertEquals(SaveMovementResult.Rejected(error), register(input))
        }
        assertTrue(observeDecember().isEmpty())
        assertTrue(database.queuedOperations().isEmpty())
    }

    @Test
    fun `filtra por rango y cuenta, y oculta los de cuentas archivadas`() = runBlocking {
        register(input(date = today))
        register(input(date = today.minusDays(3), accountId = "a2"))
        register(input(date = LocalDate.of(2026, 11, 30)))

        assertEquals(listOf(22, 19), observeDecember().map { it.date.dayOfMonth })
        assertEquals(listOf("a2"), observeDecember("a2").map { it.accountId })

        val banco = checkNotNull(database.accountDao().findById("a2"))
        database.accountDao().upsert(banco.copy(archived = true))
        assertEquals(listOf("a1"), observeDecember().map { it.accountId })
        assertEquals(1, observeDecember("a2").size)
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
