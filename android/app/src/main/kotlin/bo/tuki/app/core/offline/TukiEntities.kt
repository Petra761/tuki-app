package bo.tuki.app.core.offline

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tablas locales (Room) para trabajar sin conexión. Todo importe va en Long (centavos).

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val kind: String,
    val initialBalanceCents: Long,
    val includeInTotal: Boolean,
    val archived: Boolean,
    val createdAt: String,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val icon: String,
    val monthMovementCount: Int,
)

@Entity(tableName = "movements")
data class MovementEntity(
    @PrimaryKey val id: String,
    val type: String,
    val amountCents: Long,
    val date: String,
    val note: String?,
    val accountId: String,
    val accountName: String,
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
    val createdAt: String,
)

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val email: String,
    val name: String?,
    val plan: String,
)

@Entity(tableName = "pending_operations")
data class PendingOperationEntity(
    @PrimaryKey val operationId: String,
    val entityType: String,
    val action: String,
    val entityId: String,
    val payloadJson: String,
    val createdAtMillis: Long,
)

// Cambios que el servidor no aceptó, hasta que la persona los corrija o los descarte.
@Entity(tableName = "rejected_operations")
data class RejectedOperationEntity(
    @PrimaryKey val operationId: String,
    val payloadJson: String,
    val errorCode: String?,
    val createdAtMillis: Long,
)

@Entity(tableName = "sync_meta")
data class SyncMetaEntity(
    @PrimaryKey val id: Int = 1,
    val lastSyncedAtMillis: Long? = null,
    val lastError: String? = null,
    val lastUserId: String? = null,
)
