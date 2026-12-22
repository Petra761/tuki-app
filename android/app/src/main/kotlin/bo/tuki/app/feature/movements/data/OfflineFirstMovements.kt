package bo.tuki.app.feature.movements.data

import bo.tuki.app.core.offline.AccountDao
import bo.tuki.app.core.offline.CategoryDao
import bo.tuki.app.core.offline.MovementDao
import bo.tuki.app.core.offline.MovementEntity
import bo.tuki.app.core.offline.SyncCoordinator
import bo.tuki.app.core.offline.SyncOperationDto
import bo.tuki.app.feature.movements.domain.DeletedMovement
import bo.tuki.app.feature.movements.domain.Movement
import bo.tuki.app.feature.movements.domain.MovementError
import bo.tuki.app.feature.movements.domain.MovementInput
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.MovementsRepository
import bo.tuki.app.feature.movements.domain.SaveMovementResult
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

// Movimientos guardados en el celular, con los cambios en cola hasta "Sincronizar ahora".
internal class OfflineFirstMovements(
    private val movementDao: MovementDao,
    private val accountDao: AccountDao,
    private val categoryDao: CategoryDao,
    private val syncCoordinator: SyncCoordinator,
) : MovementsRepository {
    override fun observe(
        from: LocalDate,
        to: LocalDate,
        accountId: String?,
    ): Flow<List<Movement>> = movementDao.observeBetween(from.toString(), to.toString(), accountId)
        .map { rows -> rows.map { it.toDomain() } }

    override fun observeById(id: String): Flow<Movement?> =
        movementDao.observeById(id).map { it?.toDomain() }

    override suspend fun create(input: MovementInput): SaveMovementResult =
        withContext(Dispatchers.IO) {
            val blank = MovementEntity(
                id = syncCoordinator.newId(),
                type = input.type.code,
                amountCents = 0L,
                date = "",
                note = null,
                accountId = "",
                accountName = "",
                categoryId = "",
                categoryName = "",
                categoryIcon = "",
                createdAt = Instant.now().toString(),
            )
            save(blank, input, action = "create")
        }

    override suspend fun update(id: String, input: MovementInput): SaveMovementResult =
        withContext(Dispatchers.IO) {
            val current = movementDao.findById(id)
                ?: return@withContext rejected(MovementError.NOT_FOUND)
            save(current, input, action = "update")
        }

    override suspend fun delete(id: String): DeletedMovement? = withContext(Dispatchers.IO) {
        val current = movementDao.findById(id) ?: return@withContext null
        val operation = SyncOperationDto(
            operationId = syncCoordinator.newId(),
            entityType = "movement",
            action = "delete",
            entityId = id,
        )
        syncCoordinator.enqueue(operation) { movementDao.deleteById(id) }
        DeletedMovement(current.toDomain(), operation.operationId, current.createdAt)
    }

    // Si la eliminación ya se subió, el servidor no la revierte: se registra otro igual.
    override suspend fun undoDelete(deleted: DeletedMovement) = withContext(Dispatchers.IO) {
        val entity = deleted.movement.toEntity(deleted.createdAt)
        val undone = syncCoordinator.cancelPending(deleted.operationId) {
            movementDao.upsert(entity)
        }
        if (!undone) {
            val copy = entity.copy(id = syncCoordinator.newId())
            syncCoordinator.enqueue(copy.toOperation("create")) { movementDao.upsert(copy) }
        }
    }

    // Pasa lo elegido a la fila y deja el cambio en cola. Conserva el tipo y el momento de
    // registro de `base`, que no se editan.
    private suspend fun save(
        base: MovementEntity,
        input: MovementInput,
        action: String,
    ): SaveMovementResult {
        val account = accountDao.findById(input.accountId)?.takeIf { !it.archived }
            ?: return rejected(MovementError.ACCOUNT_NOT_AVAILABLE)
        val category = categoryDao.findById(input.categoryId)?.takeIf { it.type == base.type }
            ?: return rejected(MovementError.CATEGORY_NOT_AVAILABLE)

        val entity = base.copy(
            amountCents = input.amountCents,
            date = input.date.toString(),
            note = input.note,
            accountId = account.id,
            accountName = account.name,
            categoryId = category.id,
            categoryName = category.name,
            categoryIcon = category.icon,
        )
        // Guardar sin haber cambiado nada no deja un pendiente de más.
        if (entity == base) return SaveMovementResult.Saved(entity.id)

        syncCoordinator.enqueue(entity.toOperation(action)) { movementDao.upsert(entity) }
        return SaveMovementResult.Saved(entity.id)
    }

    private fun rejected(error: MovementError) = SaveMovementResult.Rejected(error)

    private fun MovementEntity.toOperation(action: String) = SyncOperationDto(
        operationId = syncCoordinator.newId(),
        entityType = "movement",
        action = action,
        entityId = id,
        type = type,
        amountCents = amountCents,
        date = date,
        note = note,
        accountId = accountId,
        categoryId = categoryId,
    )

    private fun Movement.toEntity(createdAt: String) = MovementEntity(
        id = id,
        type = type.code,
        amountCents = amountCents,
        date = date.toString(),
        note = note,
        accountId = accountId,
        accountName = accountName,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryIcon = categoryIcon,
        createdAt = createdAt,
    )

    private fun MovementEntity.toDomain() = Movement(
        id = id,
        type = if (type == MovementType.INCOME.code) MovementType.INCOME else MovementType.EXPENSE,
        amountCents = amountCents,
        date = LocalDate.parse(date),
        note = note,
        accountId = accountId,
        accountName = accountName,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryIcon = categoryIcon,
    )
}

// Código del contrato: `expense` o `income`.
private val MovementType.code: String get() = name.lowercase()
