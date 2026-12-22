package bo.tuki.app.feature.home.data

import bo.tuki.app.core.offline.AccountDao
import bo.tuki.app.core.offline.MovementDao
import bo.tuki.app.core.offline.ProfileDao
import bo.tuki.app.core.offline.SyncCoordinator
import bo.tuki.app.feature.home.domain.CategoryTotal
import bo.tuki.app.feature.home.domain.Dashboard
import bo.tuki.app.feature.home.domain.HomeRepository
import bo.tuki.app.feature.home.domain.RecentMovement
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Calcula el Inicio completamente desde Room (en centavos Long) para funcionar sin conexión.
internal class OfflineFirstHome(
    private val accountDao: AccountDao,
    private val movementDao: MovementDao,
    private val profileDao: ProfileDao,
    private val syncCoordinator: SyncCoordinator,
) : HomeRepository {
    override suspend fun load(month: YearMonth): Dashboard = withContext(Dispatchers.IO) {
        var accounts = accountDao.getAll()
        var movements = movementDao.getAll()

        if (accounts.isEmpty() && movements.isEmpty() &&
            syncCoordinator.currentPendingCount() == 0
        ) {
            syncCoordinator.pullSnapshotIfClean()
            accounts = accountDao.getAll()
            movements = movementDao.getAll()
            if (accounts.isEmpty() && !syncCoordinator.uiState.value.isOnline) {
                throw IOException("Sin conexión y sin datos locales")
            }
        }

        val activeAccounts = accounts.filter { !it.archived }
        val activeIds = activeAccounts.map { it.id }.toSet()

        val netByAccount = mutableMapOf<String, Long>()
        movements.forEach { movement ->
            val signed = if (movement.type ==
                "income"
            ) {
                movement.amountCents
            } else {
                -movement.amountCents
            }
            netByAccount[movement.accountId] = (netByAccount[movement.accountId] ?: 0L) + signed
        }

        val totalBalanceCents = activeAccounts
            .filter { it.includeInTotal }
            .sumOf { it.initialBalanceCents + (netByAccount[it.id] ?: 0L) }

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
