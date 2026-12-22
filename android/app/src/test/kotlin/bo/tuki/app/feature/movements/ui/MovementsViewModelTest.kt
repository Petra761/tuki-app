package bo.tuki.app.feature.movements.ui

import android.app.Application
import bo.tuki.app.core.offline.AccountEntity
import bo.tuki.app.core.offline.CategoryEntity
import bo.tuki.app.core.offline.TukiDatabase
import bo.tuki.app.core.offline.inMemoryDatabase
import bo.tuki.app.core.offline.testCoordinator
import bo.tuki.app.feature.accounts.data.OfflineFirstAccounts
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import bo.tuki.app.feature.categories.data.OfflineFirstCategories
import bo.tuki.app.feature.categories.domain.ManageCategories
import bo.tuki.app.feature.movements.data.OfflineFirstMovements
import bo.tuki.app.feature.movements.domain.MovementInput
import bo.tuki.app.feature.movements.domain.MovementType
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class MovementsViewModelTest {
    private val today = LocalDate.of(2026, 12, 22)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private lateinit var database: TukiDatabase

    @Before
    fun setUp() {
        database = inMemoryDatabase()
    }

    @After
    fun tearDown() {
        scope.cancel()
        database.close()
    }

    @Test
    fun `un movimiento nuevo aparece sin recargar`() = runBlocking {
        seedAccounts()
        val vm = viewModel()
        vm.awaitState { it.overview?.hasMovements == false }

        register("a1", 2_500L, today)

        val overview = vm.awaitState { it.overview?.hasMovements == true }.overview
        assertEquals(2_500L, overview?.expenseCents)
    }

    @Test
    fun `cambia de mes sin pasar del actual`() = runBlocking {
        seedAccounts()
        register("a1", 1_000L, LocalDate.of(2026, 11, 5))
        val vm = viewModel()

        vm.onNextMonth()
        assertEquals(YearMonth.of(2026, 12), vm.uiState.value.month)
        assertFalse(vm.uiState.value.canGoForward)

        vm.onPreviousMonth()
        val november = vm.awaitState { it.overview?.expenseCents == 1_000L }
        assertEquals(YearMonth.of(2026, 11), november.month)
        assertTrue(november.canGoForward)
    }

    @Test
    fun `el filtro por cuenta cambia el resumen y se puede quitar`() = runBlocking {
        seedAccounts()
        register("a1", 1_000L, today)
        register("a2", 4_000L, today)
        val vm = viewModel(accountId = "a2")

        val filtered = vm.awaitState { it.overview != null }
        assertEquals("Banco", filtered.account?.name)
        assertEquals(4_000L, filtered.overview?.expenseCents)

        vm.onAccountFilterSelected(null)
        val all = vm.awaitState { it.overview?.expenseCents == 5_000L }
        assertNull(all.account)
    }

    @Test
    fun `sin datos ni conexion ofrece reintentar`() = runBlocking {
        val vm = viewModel()
        vm.awaitState { it.loadFailed }

        seedAccounts()
        vm.load()

        assertFalse(vm.awaitState { it.overview != null }.loadFailed)
    }

    @Test
    fun `buscar mira todos los meses y respeta los filtros puestos`() = runBlocking {
        seedAccounts()
        register("a1", 1_000L, today, note = "Café con Ana")
        register("a2", 2_000L, LocalDate.of(2026, 3, 4), note = "cafe")
        register("a1", 3_000L, today)
        val vm = viewModel()

        vm.onSearchOpened()
        vm.onQueryChanged("CAFÉ")
        val found = vm.awaitState { it.results.size == 2 }
        assertEquals(listOf(12, 3), found.results.map { it.date.monthValue })

        vm.onAccountFilterSelected(AccountFilter("a2", "Banco"))
        vm.awaitState { state -> state.results.singleOrNull()?.date?.monthValue == 3 }

        vm.onSearchClosed()
        assertTrue(vm.uiState.value.results.isEmpty())
        assertEquals(YearMonth.of(2026, 12), vm.uiState.value.month)
    }

    @Test
    fun `filtra por varias categorias y se quitan todas juntas`() = runBlocking {
        seedAccounts()
        register("a1", 1_000L, today)
        register("a1", 4_000L, today, categoryId = "c2")
        val vm = viewModel()

        vm.onFiltersOpened()
        val options = checkNotNull(vm.awaitState { it.filterOptions != null }.filterOptions)
        assertEquals(listOf("Banco", "Efectivo"), options.accounts.map { it.name }.sorted())
        assertEquals(listOf("Comida", "Transporte"), options.categories.map { it.name })

        val food = CategoryFilter("c1", "Comida")
        vm.onCategoryToggled(food)
        vm.awaitState { it.overview?.expenseCents == 1_000L }
        vm.onCategoryToggled(CategoryFilter("c2", "Transporte"))
        assertEquals(2, vm.awaitState { it.overview?.expenseCents == 5_000L }.filterCount)
        vm.onCategoryToggled(food)
        vm.awaitState { it.overview?.expenseCents == 4_000L }

        vm.onFiltersCleared()
        assertEquals(0, vm.awaitState { it.overview?.expenseCents == 5_000L }.filterCount)
    }

    @Test
    fun `el calendario abre en hoy o al final de un mes pasado y no elige dias futuros`() =
        runBlocking {
            seedAccounts()
            val vm = viewModel()
            assertEquals(today, vm.uiState.value.selectedDay)

            vm.onDaySelected(today.plusDays(1))
            assertEquals(today, vm.uiState.value.selectedDay)
            vm.onDaySelected(LocalDate.of(2026, 12, 3))
            assertEquals(LocalDate.of(2026, 12, 3), vm.uiState.value.selectedDay)

            vm.onMonthSelected(YearMonth.of(2025, 2))
            assertEquals(LocalDate.of(2025, 2, 28), vm.uiState.value.selectedDay)
            vm.onMonthSelected(YearMonth.of(2027, 1))
            assertEquals(YearMonth.of(2025, 2), vm.uiState.value.month)
        }

    private suspend fun MovementsViewModel.awaitState(
        condition: (MovementsUiState) -> Boolean,
    ): MovementsUiState = withTimeout(5_000) { uiState.first(condition) }

    private fun viewModel(accountId: String? = null) = MovementsViewModel(
        initialAccountId = accountId,
        listAccounts = ListAccountsUseCase(
            OfflineFirstAccounts(
                database.accountDao(),
                database.movementDao(),
                testCoordinator(database, online = false),
            ),
        ),
        manageCategories = ManageCategories(
            OfflineFirstCategories(
                database.categoryDao(),
                database.accountDao(),
                database.movementDao(),
                testCoordinator(database, online = false),
            ),
        ),
        repository = repository(),
        today = { today },
        coroutineScope = scope,
    )

    private fun repository() = OfflineFirstMovements(
        database.movementDao(),
        database.accountDao(),
        database.categoryDao(),
        testCoordinator(database, online = false),
    )

    private suspend fun seedAccounts() {
        database.accountDao().upsertAll(
            listOf(
                AccountEntity("a1", "Efectivo", "cash", 0L, true, false, "2026-12-01"),
                AccountEntity("a2", "Banco", "card", 0L, true, false, "2026-12-01"),
            ),
        )
        database.categoryDao().upsertAll(
            listOf(
                CategoryEntity("c1", "Comida", "expense", "soup", 0),
                CategoryEntity("c2", "Transporte", "expense", "bus", 0),
            ),
        )
    }

    private suspend fun register(
        accountId: String,
        cents: Long,
        date: LocalDate,
        categoryId: String = "c1",
        note: String? = null,
    ) = repository().create(
        MovementInput(MovementType.EXPENSE, cents, date, note, accountId, categoryId),
    )
}
