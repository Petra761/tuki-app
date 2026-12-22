package bo.tuki.app.core.offline

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        MovementEntity::class,
        ProfileEntity::class,
        PendingOperationEntity::class,
        SyncMetaEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class TukiDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun movementDao(): MovementDao
    abstract fun profileDao(): ProfileDao
    abstract fun pendingOperationDao(): PendingOperationDao
    abstract fun syncMetaDao(): SyncMetaDao
}
