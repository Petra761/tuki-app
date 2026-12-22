package bo.tuki.app.core.offline

import androidx.room.withTransaction
import bo.tuki.app.core.network.SessionManager
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

sealed interface SyncActionResult {
    data object Success : SyncActionResult
    data object Offline : SyncActionResult
    data object Unauthorized : SyncActionResult
    data class PartialConflict(val message: String) : SyncActionResult
    data class Failed(val message: String) : SyncActionResult
}

// Coordina el estado de red, la cola local de cambios pendientes y la sincronización manual
// contra GET/POST /api/v1/sync.
class SyncCoordinator(
    private val database: TukiDatabase,
    private val syncApi: SyncApi,
    private val connectivity: ConnectivityObserver,
    private val sessionManager: SessionManager,
    private val json: Json,
    private val clock: () -> Long = System::currentTimeMillis,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) {
    private val accountDao = database.accountDao()
    private val categoryDao = database.categoryDao()
    private val movementDao = database.movementDao()
    private val profileDao = database.profileDao()
    private val pendingDao = database.pendingOperationDao()
    private val rejectedDao = database.rejectedOperationDao()
    private val metaDao = database.syncMetaDao()

    private val syncMutex = Mutex()
    private val isSyncing = MutableStateFlow(false)
    private val runtimeError = MutableStateFlow<String?>(null)

    val pendingCount: Flow<Int> = pendingDao.observeCount()

    val uiState: StateFlow<SyncUiState> = combine(
        connectivity.isOnline,
        combine(pendingDao.observeCount(), rejectedDao.observeCount(), ::Pair),
        isSyncing,
        combine(
            sessionManager.isSessionExpired,
            metaDao.observe(),
            runtimeError,
        ) { expired, meta, error -> Triple(expired, meta, error) },
    ) { isOnline, (pending, rejected), syncing, (expired, meta, currentRuntimeError) ->
        val error = currentRuntimeError ?: meta?.lastError
        val light = when {
            expired -> SyncLight.SESSION_EXPIRED
            syncing -> SyncLight.SYNCING
            !isOnline -> SyncLight.OFFLINE
            error != null || rejected > 0 -> SyncLight.ERROR
            pending > 0 -> SyncLight.PENDING
            else -> SyncLight.ONLINE
        }
        SyncUiState(
            light = light,
            isOnline = isOnline,
            pendingCount = pending,
            isSyncing = syncing,
            sessionExpired = expired,
            lastSyncedAtMillis = meta?.lastSyncedAtMillis,
            lastError = error,
            rejectedCount = rejected,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = SyncUiState(isOnline = connectivity.isOnline.value),
    )

    suspend fun currentPendingCount(): Int = withContext(Dispatchers.IO) {
        pendingDao.count()
    }

    // Guarda un cambio en la cola local para subirlo cuando el usuario pulse "Sincronizar ahora".
    // `change` lo aplica a las tablas en la misma transacción: si se guardaran por separado, un
    // snapshot que llegue entre los dos pasos borraría el dato sin ver que está pendiente.
    suspend fun enqueue(operation: SyncOperationDto, change: suspend () -> Unit = {}) =
        withContext(Dispatchers.IO) {
            database.withTransaction {
                change()
                pendingDao.enqueue(
                    PendingOperationEntity(
                        operationId = operation.operationId,
                        entityType = operation.entityType,
                        action = operation.action,
                        entityId = operation.entityId,
                        payloadJson = json.encodeToString(operation),
                        createdAtMillis = clock(),
                    ),
                )
            }
            runtimeError.value = null
        }

    // Avisa al empezar y cada vez que cambian los datos que resume Inicio, vengan de la persona
    // o de una sincronización.
    fun summaryDataChanges(): Flow<Unit> =
        database.invalidationTracker.createFlow("accounts", "movements", "profile").map { }

    // Quita de la cola un cambio que todavía no se subió y aplica `change`. Falso si ya se subió.
    // Espera a que termine una sincronización en curso, que podría estar subiéndolo.
    suspend fun cancelPending(operationId: String, change: suspend () -> Unit): Boolean =
        withContext(Dispatchers.IO) {
            syncMutex.withLock {
                database.withTransaction {
                    val wasPending = pendingDao.deleteById(operationId) > 0
                    if (wasPending) change()
                    wasPending
                }
            }
        }

    fun newId(): String = UUID.randomUUID().toString()

    // Descarga el snapshot inicial al iniciar sesión, sin pisar cambios pendientes del mismo usuario.
    suspend fun pullSnapshotIfClean(): SyncActionResult = withContext(Dispatchers.IO) {
        if (pendingDao.count() > 0) return@withContext SyncActionResult.Success
        syncNow()
    }

    // Sincronización manual disparada por el botón de la pestaña Más.
    suspend fun syncNow(): SyncActionResult = withContext(Dispatchers.IO) {
        if (!connectivity.isOnline.value) {
            return@withContext SyncActionResult.Offline
        }
        if (sessionManager.currentToken() == null) {
            return@withContext SyncActionResult.Unauthorized
        }

        syncMutex.withLock {
            isSyncing.value = true
            runtimeError.value = null
            try {
                val pending = pendingDao.getAll()
                if (pending.isEmpty()) {
                    pullSnapshotOnly()
                } else {
                    pushPendingAndRefresh(pending)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: IOException) {
                val message = "No se pudo conectar con el servidor."
                runtimeError.value = message
                SyncActionResult.Offline
            } catch (error: Exception) {
                val message = error.message?.takeIf { it.isNotBlank() }
                    ?: "No se pudo sincronizar."
                runtimeError.value = message
                SyncActionResult.Failed(message)
            } finally {
                isSyncing.value = false
            }
        }
    }

    private suspend fun pullSnapshotOnly(): SyncActionResult {
        val response = syncApi.getSnapshot()
        if (response.code() == HTTP_UNAUTHORIZED) {
            sessionManager.onTokenRejected()
            return SyncActionResult.Unauthorized
        }
        val body = response.body()
        if (!response.isSuccessful || body == null) {
            val message = "No se pudo descargar los datos (HTTP ${response.code()})."
            runtimeError.value = message
            return SyncActionResult.Failed(message)
        }
        replaceSnapshot(body, lastError = null)
        return SyncActionResult.Success
    }

    private suspend fun pushPendingAndRefresh(
        pending: List<PendingOperationEntity>,
    ): SyncActionResult {
        val operations = pending.map { json.decodeFromString<SyncOperationDto>(it.payloadJson) }
        val response = syncApi.applyBatch(SyncBatchRequestDto(operations))
        if (response.code() == HTTP_UNAUTHORIZED) {
            sessionManager.onTokenRejected()
            return SyncActionResult.Unauthorized
        }
        val body = response.body()
        if (!response.isSuccessful || body == null) {
            val message = "No se pudo subir los cambios (HTTP ${response.code()})."
            runtimeError.value = message
            return SyncActionResult.Failed(message)
        }

        val sent = pending.associateBy { it.operationId }
        val rejected = body.results.filter { it.isRejected(sent[it.operationId]) }
        database.withTransaction {
            pendingDao.deleteByIds(pending.map { it.operationId })
            rejectedDao.insertAll(
                rejected.mapNotNull { result ->
                    sent[result.operationId]?.let {
                        RejectedOperationEntity(
                            operationId = it.operationId,
                            payloadJson = it.payloadJson,
                            errorCode = result.errorCode,
                            createdAtMillis = it.createdAtMillis,
                        )
                    }
                },
            )
            applySnapshotInsideTransaction(body.snapshot, lastError = null)
        }

        val first = rejected.firstOrNull() ?: return SyncActionResult.Success
        return SyncActionResult.PartialConflict(first.message ?: first.status)
    }

    // Borrar o archivar algo que ya no existe deja las cosas como la persona quería.
    private fun SyncOperationResultDto.isRejected(operation: PendingOperationEntity?): Boolean =
        when (status) {
            "applied" -> false
            "not_found" -> operation?.action !in listOf("delete", "archive")
            else -> true
        }

    private suspend fun replaceSnapshot(snapshot: SyncSnapshotDto, lastError: String?) {
        database.withTransaction {
            applySnapshotInsideTransaction(snapshot, lastError)
        }
    }

    private suspend fun applySnapshotInsideTransaction(
        snapshot: SyncSnapshotDto,
        lastError: String?,
    ) {
        // Lo guardado mientras viajaba la petición no está en el snapshot: reemplazar las tablas
        // lo borraría de la pantalla. Se conserva lo local hasta la siguiente sincronización.
        if (pendingDao.count() == 0) {
            movementDao.clear()
            categoryDao.clear()
            accountDao.clear()
            accountDao.upsertAll(snapshot.accounts.map { it.toEntity() })
            categoryDao.upsertAll(snapshot.categories.map { it.toEntity() })
            movementDao.upsertAll(snapshot.movements.map { it.toEntity() })
        }
        val previous = metaDao.get()
        metaDao.save(
            SyncMetaEntity(
                id = 1,
                lastSyncedAtMillis = clock(),
                lastError = lastError,
                lastUserId = previous?.lastUserId,
            ),
        )
    }

    // Borra toda la caché local y los cambios pendientes (cerrar sesión o cambiar de usuario).
    suspend fun clearLocalData() = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            database.withTransaction {
                pendingDao.clear()
                rejectedDao.clear()
                movementDao.clear()
                categoryDao.clear()
                accountDao.clear()
                profileDao.clear()
                metaDao.clear()
            }
            runtimeError.value = null
        }
    }

    fun clearLocalDataAsync() {
        scope.launch { clearLocalData() }
    }

    fun pullSnapshotAsync() {
        scope.launch { pullSnapshotIfClean() }
    }

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
    }
}
