package bo.tuki.app.feature.home.data

import bo.tuki.app.core.offline.AccountDao
import bo.tuki.app.core.offline.MovementDao
import bo.tuki.app.core.offline.ProfileDao
import bo.tuki.app.core.offline.SyncCoordinator
import bo.tuki.app.core.offline.balancesByAccount
import bo.tuki.app.feature.home.domain.CategoryTotal
import bo.tuki.app.feature.home.domain.Dashboard
import bo.tuki.app.feature.home.domain.HomeRepository
import bo.tuki.app.feature.home.domain.RecentMovement
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

// Calcula el Inicio completamente desde Room (en centavos Long) para funcionar sin conexión.
internal class OfflineFirstHome(
    private val accountDao: AccountDao,
    private val movementDao: MovementDao,
    private val profileDao: ProfileDao,
    private val syncCoordinator: SyncCoordinator,
) : HomeRepository {
    override fun observe(month: YearMonth): Flow<Dashboard> = flow {
        downloadIfEmpty()
        emitAll(syncCoordinator.summaryDataChanges().map { summary(month) })
    }

    override suspend fun load(month: YearMonth): Dashboard {
        downloadIfEmpty()
        return summary(month)
    }

    // La primera vez no hay nada guardado en el celular.
    private suspend fun downloadIfEmpty() {
        if (accountDao.getAll().isNotEmpty() || movementDao.getAll().isNotEmpty() ||
            syncCoordinator.currentPendingCount() > 0
        ) {
            return
        }
        syncCoordinator.pullSnapshotIfClean()
        if (accountDao.getAll().isEmpty() && !syncCoordinator.uiState.value.isOnline) {
            throw IOException("Sin conexión y sin datos locales")
        }
    }

    private suspend fun summary(month: YearMonth): Dashboard = withContext(Dispatchers.IO) {
        val accounts = accountDao.getAll()
        val movements = movementDao.getAll()
        val activeAccounts = accounts.filter { !it.archived }
        val activeIds = activeAccounts.map { it.id }.toSet()

        val balances = balancesByAccount(accounts, movements)
        val totalBalanceCents = activeAccounts
            .filter { it.includeInTotal }
            .sumOf { balances.getValue(it.id) }

        val activeMovements = movements.filter { it.accountId in activeIds }
        val monthMovements = activeMovements.filter {
            YearMonth.from(LocalDate.parse(it.date)) == month
        }

        val incomeCents = monthMovements
            .filter { it.type == "income" }
            .sumOf { it.amountCents }
        val expenseCents = monthMovements
            .filter { it.type == "expense" }
            .sumOf { it.amountCents }

        val byCategory = monthMovements
            .groupBy { Triple(it.categoryId, it.categoryName, it.type == "expense") }
            .map { (key, rows) ->
                CategoryTotal(
                    name = key.second,
                    expense = key.third,
                    cents = rows.sumOf { it.amountCents },
                )
            }
            .sortedWith(
                compareByDescending<CategoryTotal> {
                    it.expense
                }.thenByDescending { it.cents },
            )

        val recent = activeMovements.take(5).map {
            RecentMovement(
                id = it.id,
                note = it.note,
                category = it.categoryName,
                icon = it.categoryIcon,
                date = LocalDate.parse(it.date),
                expense = it.type == "expense",
                cents = it.amountCents,
            )
        }

        val firstName = profileDao.getProfile()?.name
            ?.trim()
            ?.substringBefore(' ')
            ?.ifBlank { null }

        Dashboard(
            name = firstName,
            balance = totalBalanceCents,
            income = incomeCents,
            expense = expenseCents,
            net = incomeCents - expenseCents,
            categories = byCategory,
            recent = recent,
        )
    }
}
