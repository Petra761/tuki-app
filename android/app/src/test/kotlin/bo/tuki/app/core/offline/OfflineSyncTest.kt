package bo.tuki.app.core.offline

import android.app.Application
import android.content.Context
import androidx.room.Room
import bo.tuki.app.core.network.SessionManager
import bo.tuki.app.feature.categories.data.OfflineFirstCategories
import bo.tuki.app.feature.categories.domain.CategoryDraft
import bo.tuki.app.feature.categories.domain.CategoryError
import bo.tuki.app.feature.categories.domain.CategoryFailure
import bo.tuki.app.feature.home.data.OfflineFirstHome
import bo.tuki.app.feature.movements.domain.MovementType
import java.time.YearMonth
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class OfflineSyncTest {
    private lateinit var database: TukiDatabase
    private val onlineFlow = MutableStateFlow(true)
    private val json = Json { ignoreUnknownKeys = true }

    @Before
    fun setUp() {
        val context: Context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, TukiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `token vencido conserva pendientes y re-login del mismo usuario los mantiene`() =
        runBlocking {
            val storage = MemorySessionStorage()
            var cleared = false
            val session = SessionManager(
                storage = storage,
                clock = { 1_000L },
                onClearLocalData = { cleared = true },
            )
            session.onSessionStarted("jwt-1", expiresAtMillis = 10_000L, userId = "ana")

            val coordinator = SyncCoordinator(
                database = database,
                syncApi = FakeSyncApi(),
                connectivity = FakeConnectivity(onlineFlow),
                sessionManager = session,
                json = json,
            )
            coordinator.enqueue(
                SyncOperationDto(
                    operationId = "op-1",
                    entityType = "category",
                    action = "create",
                    entityId = "cat-1",
                    name = "Café",
                    type = "expense",
                    icon = "coffee",
                ),
            )

            session.onTokenRejected()

            assertFalse(session.isAuthenticated.value)
            assertTrue(session.isSessionExpired.value)
            assertFalse(cleared)
            assertEquals(1, coordinator.currentPendingCount())

            // Re-login con el mismo usuario conserva cambios pendientes.
            session.onSessionStarted("jwt-2", expiresAtMillis = 20_000L, userId = "ana")
            assertFalse(cleared)
            assertFalse(session.isSessionExpired.value)
            assertEquals(1, coordinator.currentPendingCount())

            // Cambiar a otro usuario dispara limpieza para aislar tenants.
            session.onSessionStarted("jwt-3", expiresAtMillis = 30_000L, userId = "beto")
            assertTrue(cleared)
        }

    @Test
    fun `offlineFirstCategories guarda en Room, detecta duplicados y encola cambios`() =
        runBlocking {
            val coordinator = buildCoordinator(FakeSyncApi())
            val repo = OfflineFirstCategories(
                categoryDao = database.categoryDao(),
                accountDao = database.accountDao(),
                movementDao = database.movementDao(),
                syncCoordinator = coordinator,
            )

            val created = repo.save(
                CategoryDraft(name = "Almuerzo", type = MovementType.EXPENSE, icon = "soup"),
            )
            assertEquals(1, database.categoryDao().getAll().size)
            assertEquals(1, coordinator.currentPendingCount())

            val duplicateError = try {
                repo.save(
                    CategoryDraft(name = "almuerzo", type = MovementType.EXPENSE, icon = "coffee"),
                )
                null
            } catch (error: CategoryFailure) {
                error.reason
            }
            assertEquals(CategoryError.DUPLICATE, duplicateError)

            repo.delete(created.id)
            assertTrue(database.categoryDao().getAll().isEmpty())
            assertEquals(2, coordinator.currentPendingCount())
        }

    @Test
    fun `offlineFirstHome calcula saldo e indicadores del mes en centavos desde Room`() =
        runBlocking {
            onlineFlow.value = false
            database.accountDao().upsertAll(
                listOf(
                    AccountEntity("a1", "Efectivo", "cash", 10_000L, true, false, "2026-12-01"),
                    AccountEntity("a2", "Deuda", "person", 50_000L, false, false, "2026-12-01"),
                    AccountEntity("a3", "Vieja", "card", 9_999L, true, true, "2026-11-01"),
                ),
            )
            database.movementDao().upsertAll(
                listOf(
                    MovementEntity(
                        "m1",
                        "income",
                        5_000L,
                        "2026-12-10",
                        "Freelance",
                        "a1",
                        "Efectivo",
                        "c1",
                        "Trabajo",
                        "briefcase",
                        "2026-12-10T10:00:00Z",
                    ),
                    MovementEntity(
                        "m2",
                        "expense",
                        2_000L,
                        "2026-12-12",
                        "Taxi",
                        "a1",
                        "Efectivo",
                        "c2",
                        "Transporte",
                        "bus",
                        "2026-12-12T10:00:00Z",
                    ),
                    MovementEntity(
                        "m3",
                        "expense",
                        1_000L,
                        "2026-12-15",
                        "Ignorar archivada",
                        "a3",
                        "Vieja",
                        "c2",
                        "Transporte",
                        "bus",
                        "2026-12-15T10:00:00Z",
                    ),
                ),
            )

            val home = OfflineFirstHome(
                accountDao = database.accountDao(),
                movementDao = database.movementDao(),
                profileDao = database.profileDao(),
                syncCoordinator = buildCoordinator(FakeSyncApi()),
            )
            val dashboard = home.load(YearMonth.of(2026, 12))

            assertEquals(13_000L, dashboard.balance)
            assertEquals(5_000L, dashboard.income)
            assertEquals(2_000L, dashboard.expense)
            assertEquals(3_000L, dashboard.net)
            assertEquals(2, dashboard.recent.size)
        }

    @Test
    fun `Inicio se actualiza solo al guardar un movimiento`() = runBlocking {
        onlineFlow.value = false
        database.accountDao().upsert(
            AccountEntity("a1", "Efectivo", "cash", 10_000L, true, false, "2026-12-01"),
        )
        val home = OfflineFirstHome(
            accountDao = database.accountDao(),
            movementDao = database.movementDao(),
            profileDao = database.profileDao(),
            syncCoordinator = buildCoordinator(FakeSyncApi()),
        )
        val balances = Channel<Long>(Channel.UNLIMITED)
        val screen = launch {
            home.observe(YearMonth.of(2026, 12)).collect { balances.send(it.balance) }
        }

        withTimeout(5_000) {
            assertEquals(10_000L, balances.receive())
            database.movementDao().upsert(
                MovementEntity(
                    id = "m1",
                    type = "expense",
                    amountCents = 2_500L,
                    date = "2026-12-10",
                    note = null,
                    accountId = "a1",
                    accountName = "Efectivo",
                    categoryId = "c1",
                    categoryName = "Comida",
                    categoryIcon = "soup",
                    createdAt = "2026-12-10T10:00:00Z",
                ),
            )
            assertEquals(7_500L, balances.receive())
        }
        screen.cancel()
    }

    @Test
    fun `syncNow sube pendientes y marca 401 como sesion vencida sin borrar cola`() = runBlocking {
        val storage = MemorySessionStorage()
        val session = SessionManager(storage = storage, clock = { 1_000L })
        session.onSessionStarted("jwt-exp", expiresAtMillis = 99_999L, userId = "ana")

        val unauthorizedCoordinator = SyncCoordinator(
            database = database,
            syncApi = FakeSyncApi(forceStatus = 401),
            connectivity = FakeConnectivity(onlineFlow),
            sessionManager = session,
            json = json,
        )
        unauthorizedCoordinator.enqueue(
            SyncOperationDto(
                "op-1",
                "category",
                "create",
                "c-1",
                name = "Pan",
                type = "expense",
                icon = "soup",
            ),
        )
        val unauthorizedResult = unauthorizedCoordinator.syncNow()

        assertEquals(SyncActionResult.Unauthorized, unauthorizedResult)
        assertTrue(session.isSessionExpired.value)
        assertEquals(1, unauthorizedCoordinator.currentPendingCount())

        // Re-login y sincronización exitosa limpia la cola y guarda snapshot.
        session.onSessionStarted("jwt-ok", expiresAtMillis = 99_999L, userId = "ana")
        val okCoordinator = SyncCoordinator(
            database = database,
            syncApi = FakeSyncApi(forceStatus = 200),
            connectivity = FakeConnectivity(onlineFlow),
            sessionManager = session,
            json = json,
        )
        val okResult = okCoordinator.syncNow()
        assertEquals(SyncActionResult.Success, okResult)
        assertEquals(0, okCoordinator.currentPendingCount())
    }

    @Test
    fun `un cambio guardado mientras sincroniza no se pisa y sube en la siguiente`() = runBlocking {
        lateinit var repo: OfflineFirstCategories
        var savedDuringSync = false
        val coordinator = buildCoordinator(
            FakeSyncApi(
                beforeResponse = {
                    if (!savedDuringSync) {
                        savedDuringSync = true
                        repo.save(CategoryDraft(null, "Café", MovementType.EXPENSE, "coffee"))
                    }
                },
            ),
        )
        repo = OfflineFirstCategories(
            database.categoryDao(),
            database.accountDao(),
            database.movementDao(),
            coordinator,
        )
        repo.save(CategoryDraft(null, "Pan", MovementType.EXPENSE, "soup"))

        assertEquals(SyncActionResult.Success, coordinator.syncNow())
        assertTrue(database.categoryDao().getAll().any { it.name == "Café" })
        assertEquals(listOf("Café"), database.queuedOperations().map { it.name })

        // Ya sin cambios nuevos, la copia del servidor vuelve a mandar.
        assertEquals(SyncActionResult.Success, coordinator.syncNow())
        assertEquals(0, coordinator.currentPendingCount())
        assertTrue(database.categoryDao().getAll().isEmpty())
    }

    @Test
    fun `una descarga no pisa lo que se guardo mientras llegaba`() = runBlocking {
        lateinit var repo: OfflineFirstCategories
        val coordinator = buildCoordinator(
            FakeSyncApi(
                beforeResponse = {
                    repo.save(CategoryDraft(null, "Café", MovementType.EXPENSE, "coffee"))
                },
            ),
        )
        repo = OfflineFirstCategories(
            database.categoryDao(),
            database.accountDao(),
            database.movementDao(),
            coordinator,
        )

        coordinator.pullSnapshotIfClean()

        assertEquals(listOf("Café"), database.categoryDao().getAll().map { it.name })
        assertEquals(1, coordinator.currentPendingCount())
    }

    private fun buildCoordinator(api: SyncApi): SyncCoordinator {
        val storage = MemorySessionStorage()
        val session = SessionManager(storage = storage, clock = { 1_000L })
        session.onSessionStarted("jwt-1", expiresAtMillis = 99_999L, userId = "ana")
        return SyncCoordinator(
            database = database,
            syncApi = api,
            connectivity = FakeConnectivity(onlineFlow),
            sessionManager = session,
            json = json,
        )
    }
}
