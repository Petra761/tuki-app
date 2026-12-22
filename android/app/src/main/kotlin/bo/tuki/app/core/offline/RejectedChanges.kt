package bo.tuki.app.core.offline

import androidx.room.withTransaction
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

enum class RejectedReason { DUPLICATE_NAME, CATEGORY_IN_USE, NOT_FOUND, INVALID }

// Un cambio que el servidor no aceptó, tal como se había guardado.
data class RejectedChange(val operation: SyncOperationDto, val reason: RejectedReason) {
    val id: String get() = operation.operationId
    val isMovement: Boolean get() = operation.entityType == "movement"
    val canRename: Boolean get() = reason == RejectedReason.DUPLICATE_NAME
}

enum class RenameResult { DONE, EMPTY_NAME, NAME_TAKEN }

// Cambios rechazados al sincronizar. Se guardan aparte de la cola para que la persona los
// corrija o los descarte: la copia del servidor ya no los trae y se perderían sin avisar.
class RejectedChanges(
    private val database: TukiDatabase,
    private val syncCoordinator: SyncCoordinator,
    private val json: Json,
) {
    private val rejectedDao = database.rejectedOperationDao()
    private val accountDao = database.accountDao()
    private val categoryDao = database.categoryDao()
    private val movementDao = database.movementDao()

    fun observe(): Flow<List<RejectedChange>> =
        rejectedDao.observeAll().map { rows -> rows.map { it.toChange() } }

    suspend fun find(id: String): RejectedChange? = withContext(Dispatchers.IO) {
        rejectedDao.findById(id)?.toChange()
    }

    suspend fun discard(id: String) = withContext(Dispatchers.IO) {
        rejectedDao.deleteById(id)
    }

    // Vuelve a poner en cola la cuenta o categoría con otro nombre, junto con lo que dependía
    // de ella: sus movimientos se rechazaron porque ella no llegó a crearse.
    suspend fun rename(id: String, newName: String): RenameResult = withContext(Dispatchers.IO) {
        val name = newName.trim()
        if (name.isEmpty()) return@withContext RenameResult.EMPTY_NAME
        database.withTransaction {
            val all = rejectedDao.getAll().map { it.toChange().operation }
            val target = all.firstOrNull { it.operationId == id }
                ?: return@withTransaction RenameResult.DONE
            if (nameIsTaken(target, name)) return@withTransaction RenameResult.NAME_TAKEN

            val entityId = target.entityId
            all.filter { entityId in listOf(it.entityId, it.accountId, it.categoryId) }
                .sortedBy { it.entityType == "movement" }
                .forEach { operation ->
                    val renames = operation.entityId == entityId && operation.name != null
                    val retry = operation.copy(
                        operationId = syncCoordinator.newId(),
                        name = if (renames) name else operation.name,
                    )
                    if (applyLocally(retry)) {
                        syncCoordinator.enqueue(retry)
                        rejectedDao.deleteById(operation.operationId)
                    }
                }
            RenameResult.DONE
        }
    }

    private suspend fun nameIsTaken(operation: SyncOperationDto, name: String): Boolean =
        if (operation.entityType == "account") {
            accountDao.getActive().any {
                it.id != operation.entityId && it.name.equals(name, ignoreCase = true)
            }
        } else {
            val type = operation.type ?: categoryDao.findById(operation.entityId)?.type
            categoryDao.getAll().any {
                it.id != operation.entityId && it.type == type &&
                    it.name.equals(name, ignoreCase = true)
            }
        }

    // Falso si lo que cambia, o aquello de lo que depende, ya no está en el celular.
    private suspend fun applyLocally(operation: SyncOperationDto): Boolean =
        when (operation.entityType) {
            "account" -> applyAccount(operation)
            "category" -> applyCategory(operation)
            else -> applyMovement(operation)
        }

    private suspend fun applyAccount(operation: SyncOperationDto): Boolean {
        val current = accountDao.findById(operation.entityId)
        val entity = when (operation.action) {
            "create" -> AccountEntity(
                id = operation.entityId,
                name = operation.name ?: return false,
                kind = operation.kind ?: return false,
                initialBalanceCents = operation.initialBalanceCents ?: 0L,
                includeInTotal = operation.includeInTotal ?: true,
                archived = false,
                createdAt = current?.createdAt ?: Instant.now().toString(),
            )

            "archive" -> current?.copy(archived = true)

            else -> current?.copy(
                name = operation.name ?: current.name,
                kind = operation.kind ?: current.kind,
                includeInTotal = operation.includeInTotal ?: current.includeInTotal,
            )
        } ?: return false
        accountDao.upsert(entity)
        movementDao.updateAccountSnapshot(entity.id, entity.name)
        return true
    }

    private suspend fun applyCategory(operation: SyncOperationDto): Boolean {
        val current = categoryDao.findById(operation.entityId)
        if (operation.action == "delete") return false
        val entity = CategoryEntity(
            id = operation.entityId,
            name = operation.name ?: return false,
            type = operation.type ?: current?.type ?: return false,
            icon = operation.icon ?: return false,
            monthMovementCount = current?.monthMovementCount ?: 0,
        )
        categoryDao.upsert(entity)
        movementDao.updateCategorySnapshot(entity.id, entity.name, entity.icon)
        return true
    }

    private suspend fun applyMovement(operation: SyncOperationDto): Boolean {
        val current = movementDao.findById(operation.entityId)
        if (operation.action != "create" && current == null) return false
        val account = operation.accountId?.let { accountDao.findById(it) }
            ?.takeIf { !it.archived } ?: return false
        val category = operation.categoryId?.let { categoryDao.findById(it) } ?: return false
        movementDao.upsert(
            MovementEntity(
                id = operation.entityId,
                type = operation.type ?: current?.type ?: return false,
                amountCents = operation.amountCents ?: return false,
                date = operation.date ?: return false,
                note = operation.note,
                accountId = account.id,
                accountName = account.name,
                categoryId = category.id,
                categoryName = category.name,
                categoryIcon = category.icon,
                createdAt = current?.createdAt ?: Instant.now().toString(),
            ),
        )
        return true
    }

    private fun RejectedOperationEntity.toChange() = RejectedChange(
        operation = json.decodeFromString(payloadJson),
        reason = when (errorCode) {
            "duplicate_name" -> RejectedReason.DUPLICATE_NAME
            "category_in_use" -> RejectedReason.CATEGORY_IN_USE
            "not_found" -> RejectedReason.NOT_FOUND
            else -> RejectedReason.INVALID
        },
    )
}
