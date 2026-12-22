package bo.tuki.app.core.offline

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import bo.tuki.app.feature.movements.data.OfflineFirstMovements
import bo.tuki.app.feature.movements.domain.MovementInput
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.SaveMovementResult
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class RejectedChangesTest {
    private val date = LocalDate.of(2026, 12, 22)
    private lateinit var database: TukiDatabase

    @Before
    fun setUp() {
        database = inMemoryDatabase()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun `un cambio rechazado se guarda y no vuelve a la cola`() = runBlocking {
        val sync = coordinator { if (it.entityType == "account") "duplicate_name" else null }
        sync.enqueue(account("op-1", "a1", "Banco"))

        assertTrue(sync.syncNow() is SyncActionResult.PartialConflict)

        val rejected = rejectedChanges(sync).observe().first().single()
        assertEquals("Banco", rejected.operation.name)
        assertEquals(RejectedReason.DUPLICATE_NAME, rejected.reason)
        assertEquals(0, sync.currentPendingCount())
    }

    @Test
    fun `borrar algo que ya no existe no es un rechazo pero editarlo si`() = runBlocking {
        val sync = coordinator { "not_found" }
        sync.enqueue(SyncOperationDto("op-1", "movement", "delete", "m1"))
        sync.enqueue(movement("op-2", "update"))

        sync.syncNow()

        assertEquals(
            listOf("op-2"),
            rejectedChanges(sync).observe().first().map { it.id },
        )
    }

    @Test
    fun `renombrar vuelve a poner en cola la cuenta y sus movimientos`() = runBlocking {
        database.categoryDao().upsert(CategoryEntity("c1", "Comida", "expense", "soup", 0))
        val sync = coordinator()
        reject(account("op-1", "a1", "Banco"), "duplicate_name")
        reject(movement("op-2", "create"), "validation_error")
        database.accountDao().upsert(
            AccountEntity("a9", "Banco", "card", 0L, true, false, "2026-12-01"),
        )
        val changes = rejectedChanges(sync)

        assertEquals(RenameResult.EMPTY_NAME, changes.rename("op-1", "  "))
        assertEquals(RenameResult.NAME_TAKEN, changes.rename("op-1", "banco"))
        assertEquals(RenameResult.DONE, changes.rename("op-1", " Banco 2 "))

        val queued = database.queuedOperations()
        assertEquals(listOf("account", "movement"), queued.map { it.entityType })
        assertEquals("Banco 2", queued.first().name)
        assertEquals("Banco 2", database.movementDao().findById("m1")?.accountName)
        assertTrue(changes.observe().first().isEmpty())
    }

    @Test
    fun `lo que aun no se puede reintentar sigue rechazado`() = runBlocking {
        // La categoría del movimiento ya no está: renombrar la cuenta no lo pierde.
        val sync = coordinator()
        reject(account("op-1", "a1", "Banco"), "duplicate_name")
        reject(movement("op-2", "create"), "validation_error")
        val changes = rejectedChanges(sync)

        changes.rename("op-1", "Banco 2")

        assertEquals(listOf("op-2"), changes.observe().first().map { it.id })
        assertEquals(1, sync.currentPendingCount())
    }

    @Test
    fun `cerrar sesion borra los rechazados`() = runBlocking {
        val sync = coordinator()
        reject(account("op-1", "a1", "Banco"), "duplicate_name")

        sync.clearLocalData()

        assertTrue(database.rejectedOperationDao().getAll().isEmpty())
    }

    @Test
    fun `deshacer una eliminacion sin subir la quita de la cola`() = runBlocking {
        val sync = coordinator()
        val movements = movements(sync)
        val id = seedMovement(movements)

        val deleted = movements.delete(id)!!
        assertNull(movements.observeById(id).first())
        movements.undoDelete(deleted)

        assertEquals("Almuerzo", movements.observeById(id).first()?.note)
        assertEquals(listOf("create"), database.queuedOperations().map { it.action })
        assertNull(movements.delete("no-existe"))
    }

    @Test
    fun `deshacer una eliminacion ya subida registra otro igual`() = runBlocking {
        val sync = coordinator()
        val movements = movements(sync)
        val deleted = movements.delete(seedMovement(movements))!!
        sync.syncNow()

        movements.undoDelete(deleted)

        val operation = database.queuedOperations().single()
        assertEquals("create", operation.action)
        assertEquals(4_000L, operation.amountCents)
        assertTrue(operation.entityId != deleted.movement.id)
        assertEquals("Almuerzo", movements.observeById(operation.entityId).first()?.note)
    }

    @Test
    fun `actualizar la app conserva los cambios sin subir`() {
        val context: Context = RuntimeEnvironment.getApplication()
        val name = "migracion.db"
        fun open() = Room.databaseBuilder(context, TukiDatabase::class.java, name)
            .addMigrations(MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        val before = open()
        runBlocking {
            before.pendingOperationDao().enqueue(
                PendingOperationEntity("op-1", "movement", "create", "m1", "{}", 1L),
            )
        }
        before.close()
        // Deja el archivo como lo creó la versión 1.
        SQLiteDatabase.openDatabase(
            context.getDatabasePath(name).path,
            null,
            SQLiteDatabase.OPEN_READWRITE,
        ).use {
            it.execSQL("DROP TABLE rejected_operations")
            it.version = 1
        }

        val after = open()
        runBlocking {
            assertEquals("op-1", after.pendingOperationDao().getAll().single().operationId)
            assertTrue(after.rejectedOperationDao().getAll().isEmpty())
        }
        after.close()
    }

    private fun coordinator(errorFor: (SyncOperationDto) -> String? = { null }) =
        testCoordinator(database, api = FakeSyncApi(errorFor = errorFor))

    private fun rejectedChanges(sync: SyncCoordinator) = RejectedChanges(database, sync, Json)

    private fun movements(sync: SyncCoordinator) = OfflineFirstMovements(
        movementDao = database.movementDao(),
        accountDao = database.accountDao(),
        categoryDao = database.categoryDao(),
        syncCoordinator = sync,
    )

    private suspend fun seedMovement(movements: OfflineFirstMovements): String {
        database.accountDao().upsert(
            AccountEntity("a1", "Efectivo", "cash", 0L, true, false, "2026-12-01"),
        )
        database.categoryDao().upsert(CategoryEntity("c1", "Comida", "expense", "soup", 0))
        val input = MovementInput(MovementType.EXPENSE, 4_000L, date, "Almuerzo", "a1", "c1")
        return (movements.create(input) as SaveMovementResult.Saved).id
    }

    private suspend fun reject(operation: SyncOperationDto, errorCode: String) =
        database.rejectedOperationDao().insertAll(
            listOf(
                RejectedOperationEntity(
                    operationId = operation.operationId,
                    payloadJson = Json.encodeToString(operation),
                    errorCode = errorCode,
                    createdAtMillis = 1L,
                ),
            ),
        )

    private fun account(id: String, entityId: String, name: String) = SyncOperationDto(
        operationId = id,
        entityType = "account",
        action = "create",
        entityId = entityId,
        name = name,
        kind = "card",
        initialBalanceCents = 0L,
        includeInTotal = true,
    )

    private fun movement(id: String, action: String) = SyncOperationDto(
        operationId = id,
        entityType = "movement",
        action = action,
        entityId = "m1",
        type = "expense",
        amountCents = 4_000L,
        date = date.toString(),
        accountId = "a1",
        categoryId = "c1",
    )
}
