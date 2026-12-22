package bo.tuki.app.feature.categories.data

import bo.tuki.app.core.offline.AccountDao
import bo.tuki.app.core.offline.CategoryDao
import bo.tuki.app.core.offline.CategoryEntity
import bo.tuki.app.core.offline.MovementDao
import bo.tuki.app.core.offline.SyncCoordinator
import bo.tuki.app.core.offline.SyncOperationDto
import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.categories.domain.CategoryDraft
import bo.tuki.app.feature.categories.domain.CategoryError
import bo.tuki.app.feature.categories.domain.CategoryFailure
import bo.tuki.app.feature.categories.domain.CategoryRepository
import bo.tuki.app.feature.movements.domain.MovementType
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Repositorio offline-first de categorías: lee y guarda en Room y encola cambios para
// subirlos cuando el usuario pulse "Sincronizar ahora" en la pestaña Más.
internal class OfflineFirstCategories(
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
    private val movementDao: MovementDao,
    private val syncCoordinator: SyncCoordinator,
) : CategoryRepository {
    override suspend fun list(): List<Category> = withContext(Dispatchers.IO) {
        if (categoryDao.getAll().isEmpty() && syncCoordinator.currentPendingCount() == 0) {
            syncCoordinator.pullSnapshotIfClean()
        }
        val categories = categoryDao.getAll()
        val archivedIds = accountDao.getAll().filter { it.archived }.map { it.id }.toSet()
        val firstDay = YearMonth.now(BOLIVIA_ZONE).atDay(1)
        val countsByCategory = movementDao.getAll()
            .filter { it.accountId !in archivedIds && !LocalDate.parse(it.date).isBefore(firstDay) }
            .groupingBy { it.categoryId }
            .eachCount()

        categories.map { entity ->
            val kind = MovementType.entries.firstOrNull {
                it.name.equals(entity.type, ignoreCase = true)
            } ?: MovementType.EXPENSE
            Category(
                id = entity.id,
                name = entity.name,
                type = kind,
                icon = entity.icon,
                monthMovementCount = countsByCategory[entity.id] ?: entity.monthMovementCount,
            )
        }
    }

    override suspend fun save(draft: CategoryDraft): Category = withContext(Dispatchers.IO) {
        val typeCode = draft.type.name.lowercase()
        val existing = categoryDao.getAll()
        val duplicate = existing.any {
            it.type.equals(typeCode, ignoreCase = true) &&
                it.name.trim().equals(draft.name.trim(), ignoreCase = true) &&
                it.id != draft.id
        }
        if (duplicate) {
            throw CategoryFailure(CategoryError.DUPLICATE)
        }

        val isCreate = draft.id == null
        val id = draft.id ?: syncCoordinator.newId()
        val current = if (isCreate) null else categoryDao.findById(id)
        if (!isCreate && current == null) {
            throw CategoryFailure(CategoryError.MISSING)
        }

        val entity = CategoryEntity(
            id = id,
            name = draft.name.trim(),
            type = current?.type ?: typeCode,
            icon = draft.icon,
            monthMovementCount = current?.monthMovementCount ?: 0,
        )
        categoryDao.upsert(entity)
        if (!isCreate) {
            movementDao.updateCategorySnapshot(id, entity.name, entity.icon)
        }
        syncCoordinator.enqueue(
            SyncOperationDto(
                operationId = syncCoordinator.newId(),
                entityType = "category",
                action = if (isCreate) "create" else "update",
                entityId = id,
                name = entity.name,
                type = if (isCreate) entity.type else null,
                icon = entity.icon,
            ),
        )
        Category(
            id = entity.id,
            name = entity.name,
            type = draft.type,
            icon = entity.icon,
            monthMovementCount = entity.monthMovementCount,
        )
    }

    override suspend fun delete(id: String) = withContext(Dispatchers.IO) {
        val usage = movementDao.countByCategory(id)
        if (usage > 0) {
            throw CategoryFailure(CategoryError.IN_USE, count = usage)
        }
        categoryDao.deleteById(id)
        syncCoordinator.enqueue(
            SyncOperationDto(
                operationId = syncCoordinator.newId(),
                entityType = "category",
                action = "delete",
                entityId = id,
            ),
        )
    }

    private companion object {
        val BOLIVIA_ZONE: ZoneId = ZoneId.of("America/La_Paz")
    }
}
