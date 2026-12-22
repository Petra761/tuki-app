package bo.tuki.app.feature.movements.data

import bo.tuki.app.core.offline.AccountDao
import bo.tuki.app.core.offline.CategoryDao
import bo.tuki.app.core.offline.MovementDao
import bo.tuki.app.core.offline.MovementEntity
import bo.tuki.app.core.offline.SyncCoordinator
import bo.tuki.app.core.offline.SyncOperationDto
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

    override suspend fun create(input: MovementInput): SaveMovementResult =
        withContext(Dispatchers.IO) {
            val account = accountDao.findById(input.accountId)?.takeIf { !it.archived }
                ?: return@withContext rejected(MovementError.ACCOUNT_NOT_AVAILABLE)
            val category = categoryDao.findById(input.categoryId)
                ?.takeIf { it.type == input.type.code }
                ?: return@withContext rejected(MovementError.CATEGORY_NOT_AVAILABLE)

            val entity = MovementEntity(
                id = syncCoordinator.newId(),
                type = input.type.code,
                amountCents = input.amountCents,
                date = input.date.toString(),
                note = input.note,
                accountId = account.id,
                accountName = account.name,
                categoryId = category.id,
                categoryName = category.name,
                categoryIcon = category.icon,
                createdAt = Instant.now().toString(),
            )
            movementDao.upsert(entity)
            syncCoordinator.enqueue(
                SyncOperationDto(
                    operationId = syncCoordinator.newId(),
                    entityType = "movement",
                    action = "create",
                    entityId = entity.id,
                    type = entity.type,
                    amountCents = entity.amountCents,
                    date = entity.date,
                    note = entity.note,
                    accountId = entity.accountId,
                    categoryId = entity.categoryId,
                ),
            )
            SaveMovementResult.Saved(entity.id)
        }

    private fun rejected(error: MovementError) = SaveMovementResult.Rejected(error)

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
