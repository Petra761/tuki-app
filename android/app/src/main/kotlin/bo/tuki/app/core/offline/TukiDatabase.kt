package bo.tuki.app.core.offline

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        MovementEntity::class,
        ProfileEntity::class,
        PendingOperationEntity::class,
        RejectedOperationEntity::class,
        SyncMetaEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class TukiDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun movementDao(): MovementDao
    abstract fun profileDao(): ProfileDao
    abstract fun pendingOperationDao(): PendingOperationDao
    abstract fun rejectedOperationDao(): RejectedOperationDao
    abstract fun syncMetaDao(): SyncMetaDao
}

// Agrega los cambios rechazados sin tocar lo que ya hay: puede haber cambios sin subir.
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `rejected_operations` (" +
                "`operationId` TEXT NOT NULL, `payloadJson` TEXT NOT NULL, " +
                "`errorCode` TEXT, `createdAtMillis` INTEGER NOT NULL, " +
                "PRIMARY KEY(`operationId`))",
        )
    }
}
