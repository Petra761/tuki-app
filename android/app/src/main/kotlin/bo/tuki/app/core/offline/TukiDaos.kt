package bo.tuki.app.core.offline

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY createdAt ASC")
    suspend fun getAll(): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE archived = 0 ORDER BY name ASC")
    suspend fun getActive(): List<AccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AccountEntity)

    @Query("DELETE FROM accounts")
    suspend fun clear()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY type ASC, name ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM categories")
    suspend fun clear()
}

@Dao
interface MovementDao {
    @Query("SELECT * FROM movements ORDER BY date DESC, createdAt DESC, id DESC")
    suspend fun getAll(): List<MovementEntity>

    // Sin cuenta pedida, deja fuera los movimientos de las archivadas.
    @Query(
        "SELECT movements.* FROM movements " +
            "INNER JOIN accounts ON accounts.id = movements.accountId " +
            "WHERE movements.date BETWEEN :from AND :to " +
            "AND ((:accountId IS NULL AND accounts.archived = 0) " +
            "OR movements.accountId = :accountId) " +
            "ORDER BY movements.date DESC, movements.createdAt DESC, movements.id DESC",
    )
    fun observeBetween(from: String, to: String, accountId: String?): Flow<List<MovementEntity>>

    @Query("SELECT * FROM movements WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<MovementEntity?>

    @Query("SELECT * FROM movements WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): MovementEntity?

    @Query("SELECT COUNT(*) FROM movements WHERE categoryId = :categoryId")
    suspend fun countByCategory(categoryId: String): Int

    @Query(
        "UPDATE movements SET categoryName = :name, categoryIcon = :icon WHERE categoryId = :categoryId",
    )
    suspend fun updateCategorySnapshot(categoryId: String, name: String, icon: String)

    @Query("UPDATE movements SET accountName = :name WHERE accountId = :accountId")
    suspend fun updateAccountSnapshot(accountId: String, name: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MovementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MovementEntity)

    @Query("DELETE FROM movements WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM movements")
    suspend fun clear()
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile LIMIT 1")
    suspend fun getProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(profile: ProfileEntity)

    @Query("DELETE FROM profile")
    suspend fun clear()
}

@Dao
interface PendingOperationDao {
    @Query("SELECT * FROM pending_operations ORDER BY createdAtMillis ASC, rowid ASC")
    suspend fun getAll(): List<PendingOperationEntity>

    @Query("SELECT COUNT(*) FROM pending_operations")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM pending_operations")
    suspend fun count(): Int

    // Cuántos cambios quitó de la cola: 0 si ese ya se había subido.
    @Query("DELETE FROM pending_operations WHERE operationId = :id")
    suspend fun deleteById(id: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(operation: PendingOperationEntity)

    @Query("DELETE FROM pending_operations WHERE operationId IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM pending_operations")
    suspend fun clear()
}

@Dao
interface RejectedOperationDao {
    @Query("SELECT * FROM rejected_operations ORDER BY createdAtMillis ASC, rowid ASC")
    fun observeAll(): Flow<List<RejectedOperationEntity>>

    @Query("SELECT * FROM rejected_operations ORDER BY createdAtMillis ASC, rowid ASC")
    suspend fun getAll(): List<RejectedOperationEntity>

    @Query("SELECT * FROM rejected_operations WHERE operationId = :id LIMIT 1")
    suspend fun findById(id: String): RejectedOperationEntity?

    @Query("SELECT COUNT(*) FROM rejected_operations")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RejectedOperationEntity>)

    @Query("DELETE FROM rejected_operations WHERE operationId = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM rejected_operations")
    suspend fun clear()
}

@Dao
interface SyncMetaDao {
    @Query("SELECT * FROM sync_meta WHERE id = 1 LIMIT 1")
    fun observe(): Flow<SyncMetaEntity?>

    @Query("SELECT * FROM sync_meta WHERE id = 1 LIMIT 1")
    suspend fun get(): SyncMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(meta: SyncMetaEntity)

    @Query("DELETE FROM sync_meta")
    suspend fun clear()
}
