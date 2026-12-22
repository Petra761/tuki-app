package bo.tuki.app.feature.accounts.data

import android.app.Application
import bo.tuki.app.core.offline.AccountEntity
import bo.tuki.app.core.offline.MovementEntity
import bo.tuki.app.core.offline.TukiDatabase
import bo.tuki.app.core.offline.inMemoryDatabase
import bo.tuki.app.core.offline.queuedOperations
import bo.tuki.app.core.offline.testCoordinator
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.NewAccountInput
import bo.tuki.app.feature.accounts.domain.UpdateAccountInput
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
class OfflineFirstAccountsTest {
    private lateinit var database: TukiDatabase

    @Before
    fun setUp() {
        database = inMemoryDatabase()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun `el saldo cuenta los movimientos guardados en el celular`() = runBlocking {
        database.accountDao().upsertAll(
            listOf(
                account("a1", "Efectivo", initial = 10_000L),
                account("a2", "Ana", initial = 7_000L).copy(includeInTotal = false),
                account("a3", "Vieja", initial = 5_000L).copy(archived = true),
            ),
        )
        database.movementDao().upsertAll(
            listOf(
                movement("m1", "a1", "expense", 2_500L),
                movement("m2", "a1", "income", 1_000L),
                // Un reembolso es un gasto negativo: devuelve dinero a la cuenta.
                movement("m3", "a1", "expense", -500L),
            ),
        )

        val accounts = success(repository().listAccounts())

        assertEquals(listOf("a1", "a2"), accounts.map { it.id })
        assertEquals(9_000L, accounts.first().balanceCents)
        assertEquals(9_000L, success(repository().getTotalBalance()))
    }

    @Test
    fun `crear sin conexion guarda la cuenta y la deja en cola`() = runBlocking {
        val created = success(repository(online = false).createAccount(newAccount("Ahorro")))

        assertEquals(3_000L, created.balanceCents)
        val queued = database.queuedOperations().single()
        assertEquals("account" to "create", queued.entityType to queued.action)
        assertEquals(created.id, queued.entityId)
        assertEquals("cash", queued.kind)
        assertEquals(3_000L, queued.initialBalanceCents)
    }

    @Test
    fun `no repite el nombre de una cuenta activa pero si el de una archivada`() = runBlocking {
        database.accountDao().upsertAll(
            listOf(
                account("a1", "Efectivo"),
                account("a2", "Vieja").copy(archived = true),
            ),
        )

        assertEquals(
            AccountsResult.Failure(AccountsError.DuplicateName),
            repository().createAccount(newAccount("efectivo")),
        )
        assertTrue(database.queuedOperations().isEmpty())
        success(repository().createAccount(newAccount("Vieja")))
        Unit
    }

    @Test
    fun `editar cambia el nombre tambien en sus movimientos`() = runBlocking {
        database.accountDao().upsert(account("a1", "Efectivo"))
        database.movementDao().upsert(movement("m1", "a1", "expense", 100L))

        val updated = success(
            repository().updateAccount(
                "a1",
                UpdateAccountInput("Billetera", AccountKind.CARD, includeInTotal = false),
            ),
        )

        assertEquals("Billetera", updated.name)
        assertEquals("Billetera", database.movementDao().getAll().single().accountName)
        assertEquals("update", database.queuedOperations().single().action)
    }

    @Test
    fun `archivar saca la cuenta de la lista y la deja en cola`() = runBlocking {
        database.accountDao().upsertAll(listOf(account("a1", "Efectivo"), account("a2", "Banco")))

        success(repository().archiveAccount("a1"))

        assertEquals(listOf("a2"), success(repository().listAccounts()).map { it.id })
        assertEquals("archive", database.queuedOperations().single().action)
    }

    @Test
    fun `sin datos ni conexion avisa que no hay red`() = runBlocking {
        assertEquals(
            AccountsResult.Failure(AccountsError.Network),
            repository(online = false).listAccounts(),
        )
    }

    private fun repository(online: Boolean = true) = OfflineFirstAccounts(
        accountDao = database.accountDao(),
        movementDao = database.movementDao(),
        syncCoordinator = testCoordinator(database, online),
    )

    private fun <T> success(result: AccountsResult<T>): T =
        (result as AccountsResult.Success<T>).value

    private fun newAccount(name: String) =
        NewAccountInput(name, AccountKind.CASH, initialBalanceCents = 3_000L, includeInTotal = true)

    private fun account(id: String, name: String, initial: Long = 0L) = AccountEntity(
        id = id,
        name = name,
        kind = "cash",
        initialBalanceCents = initial,
        includeInTotal = true,
        archived = false,
        createdAt = "2026-12-01T10:00:0${id.last()}Z",
    )

    private fun movement(id: String, accountId: String, type: String, cents: Long) = MovementEntity(
        id = id,
        type = type,
        amountCents = cents,
        date = "2026-12-10",
        note = null,
        accountId = accountId,
        accountName = "Efectivo",
        categoryId = "c1",
        categoryName = "Comida",
        categoryIcon = "soup",
        createdAt = "2026-12-10T10:00:00Z",
    )
}
