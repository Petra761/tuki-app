package bo.tuki.app.feature.accounts.data

import bo.tuki.app.core.offline.AccountDao
import bo.tuki.app.core.offline.AccountEntity
import bo.tuki.app.core.offline.MovementDao
import bo.tuki.app.core.offline.SyncActionResult
import bo.tuki.app.core.offline.SyncCoordinator
import bo.tuki.app.core.offline.SyncOperationDto
import bo.tuki.app.core.offline.balancesByAccount
import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsRepository
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.NewAccountInput
import bo.tuki.app.feature.accounts.domain.UpdateAccountInput
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Cuentas guardadas en el celular. Los cambios quedan en cola hasta que la persona pulse
// "Sincronizar ahora". El saldo se calcula aquí para contar los movimientos sin subir.
internal class OfflineFirstAccounts(
    private val accountDao: AccountDao,
    private val movementDao: MovementDao,
    private val syncCoordinator: SyncCoordinator,
) : AccountsRepository {
    override suspend fun listAccounts(): AccountsResult<List<Account>> = local {
        downloadIfEmpty()?.let { return@local AccountsResult.Failure(it) }
        AccountsResult.Success(allAccounts().filter { !it.archived })
    }

    override suspend fun getTotalBalance(): AccountsResult<Long> = local {
        AccountsResult.Success(
            allAccounts().filter { !it.archived && it.includeInTotal }.sumOf { it.balanceCents },
        )
    }

    override suspend fun getAccount(accountId: String): AccountsResult<Account> = local {
        findAccount(accountId)
    }

    override suspend fun createAccount(input: NewAccountInput): AccountsResult<Account> = local {
        if (nameIsTaken(input.name)) {
            return@local AccountsResult.Failure(AccountsError.DuplicateName)
        }
        val entity = AccountEntity(
            id = syncCoordinator.newId(),
            name = input.name,
            kind = input.kind.code,
            initialBalanceCents = input.initialBalanceCents,
            includeInTotal = input.includeInTotal,
            archived = false,
            createdAt = Instant.now().toString(),
        )
        syncCoordinator.enqueue(
            operation(entity.id, "create").copy(
                name = entity.name,
                kind = entity.kind,
                initialBalanceCents = entity.initialBalanceCents,
                includeInTotal = entity.includeInTotal,
            ),
        ) { accountDao.upsert(entity) }
        findAccount(entity.id)
    }

    override suspend fun updateAccount(
        accountId: String,
        input: UpdateAccountInput,
    ): AccountsResult<Account> = local {
        val current = accountDao.findById(accountId)
            ?: return@local AccountsResult.Failure(AccountsError.NotFound)
        if (nameIsTaken(input.name, exceptId = accountId)) {
            return@local AccountsResult.Failure(AccountsError.DuplicateName)
        }
        val entity = current.copy(
            name = input.name,
            kind = input.kind.code,
            includeInTotal = input.includeInTotal,
        )
        syncCoordinator.enqueue(
            operation(accountId, "update").copy(
                name = entity.name,
                kind = entity.kind,
                includeInTotal = entity.includeInTotal,
            ),
        ) {
            accountDao.upsert(entity)
            movementDao.updateAccountSnapshot(accountId, entity.name)
        }
        findAccount(accountId)
    }

    override suspend fun archiveAccount(accountId: String): AccountsResult<Unit> = local {
        val current = accountDao.findById(accountId)
            ?: return@local AccountsResult.Failure(AccountsError.NotFound)
        syncCoordinator.enqueue(operation(accountId, "archive")) {
            accountDao.upsert(current.copy(archived = true))
        }
        AccountsResult.Success(Unit)
    }

    private suspend fun <T> local(block: suspend () -> AccountsResult<T>): AccountsResult<T> =
        withContext(Dispatchers.IO) { block() }

    // La primera vez no hay nada guardado: se descarga. Devuelve el error si no se pudo.
    private suspend fun downloadIfEmpty(): AccountsError? {
        if (accountDao.getAll().isNotEmpty() || syncCoordinator.currentPendingCount() > 0) {
            return null
        }
        return when (syncCoordinator.pullSnapshotIfClean()) {
            SyncActionResult.Success, is SyncActionResult.PartialConflict -> null
            SyncActionResult.Offline -> AccountsError.Network
            SyncActionResult.Unauthorized -> AccountsError.Unauthorized
            is SyncActionResult.Failed -> AccountsError.ServiceUnavailable
        }
    }

    private suspend fun findAccount(accountId: String): AccountsResult<Account> =
        allAccounts().firstOrNull { it.id == accountId }
            ?.let { AccountsResult.Success(it) }
            ?: AccountsResult.Failure(AccountsError.NotFound)

    private suspend fun allAccounts(): List<Account> {
        val accounts = accountDao.getAll()
        val balances = balancesByAccount(accounts, movementDao.getAll())
        return accounts.map { it.toDomain(balances.getValue(it.id)) }
    }

    // Igual que el backend: el nombre no se repite entre las cuentas activas.
    private suspend fun nameIsTaken(name: String, exceptId: String? = null): Boolean =
        accountDao.getActive().any {
            it.id != exceptId && it.name.equals(name, ignoreCase = true)
        }

    private fun operation(accountId: String, action: String) = SyncOperationDto(
        operationId = syncCoordinator.newId(),
        entityType = "account",
        action = action,
        entityId = accountId,
    )

    private fun AccountEntity.toDomain(balanceCents: Long) = Account(
        id = id,
        name = name,
        kind = AccountKind.fromCode(kind) ?: AccountKind.CASH,
        initialBalanceCents = initialBalanceCents,
        balanceCents = balanceCents,
        includeInTotal = includeInTotal,
        archived = archived,
        createdAt = createdAt,
    )
}
