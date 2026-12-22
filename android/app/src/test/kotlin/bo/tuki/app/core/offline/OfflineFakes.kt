package bo.tuki.app.core.offline

import android.content.Context
import androidx.room.Room
import bo.tuki.app.core.network.SessionManager
import bo.tuki.app.feature.auth.domain.SessionStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.robolectric.RuntimeEnvironment
import retrofit2.Response

// Dobles de prueba del modo offline, compartidos por las pruebas de cada feature.

internal fun inMemoryDatabase(): TukiDatabase {
    val context: Context = RuntimeEnvironment.getApplication()
    return Room.inMemoryDatabaseBuilder(context, TukiDatabase::class.java)
        .allowMainThreadQueries()
        .build()
}

internal fun testCoordinator(
    database: TukiDatabase,
    online: Boolean = true,
    api: SyncApi = FakeSyncApi(),
): SyncCoordinator {
    val session = SessionManager(storage = MemorySessionStorage(), clock = { 1_000L })
    session.onSessionStarted("jwt-1", expiresAtMillis = 99_999L, userId = "ana")
    return SyncCoordinator(
        database = database,
        syncApi = api,
        connectivity = FakeConnectivity(MutableStateFlow(online)),
        sessionManager = session,
        json = Json { ignoreUnknownKeys = true },
    )
}

// Lo que quedó en cola para subir, en orden.
internal suspend fun TukiDatabase.queuedOperations(): List<SyncOperationDto> =
    pendingOperationDao().getAll().map { Json.decodeFromString(it.payloadJson) }

internal class FakeConnectivity(override val isOnline: StateFlow<Boolean>) : ConnectivityObserver

internal class MemorySessionStorage : SessionStorage {
    private var token: String? = null
    private var expiresAt: Long = 0L
    private var lastUserId: String? = null

    override fun saveToken(accessToken: String, expiresAtMillis: Long) {
        token = accessToken
        expiresAt = expiresAtMillis
    }

    override fun getValidToken(nowMillis: Long): String? =
        if (token != null && expiresAt > nowMillis) token else null

    override fun clear() {
        token = null
        expiresAt = 0L
    }

    override fun saveLastUserId(userId: String) {
        lastUserId = userId
    }

    override fun getLastUserId(): String? = lastUserId

    override fun clearLastUserId() {
        lastUserId = null
    }
}

// `beforeResponse` corre con la petición en vuelo, como un cambio guardado mientras sincroniza.
internal class FakeSyncApi(
    private val forceStatus: Int = 200,
    private val beforeResponse: suspend () -> Unit = {},
    // Código de error con el que el servidor rechaza un cambio; nulo si lo acepta.
    private val errorFor: (SyncOperationDto) -> String? = { null },
) : SyncApi {
    private val emptySnapshot = SyncSnapshotDto(
        serverTime = "2026-12-22T06:00:00Z",
        accounts = emptyList(),
        categories = emptyList(),
        movements = emptyList(),
    )

    override suspend fun getSnapshot(): Response<SyncSnapshotDto> {
        beforeResponse()
        return if (forceStatus == 200) {
            Response.success(emptySnapshot)
        } else {
            Response.error(forceStatus, "{}".toResponseBody("application/json".toMediaType()))
        }
    }

    override suspend fun applyBatch(request: SyncBatchRequestDto): Response<SyncBatchResponseDto> {
        beforeResponse()
        return if (forceStatus == 200) {
            Response.success(
                SyncBatchResponseDto(
                    results = request.operations.map {
                        val error = errorFor(it)
                        val status = when (error) {
                            null -> "applied"
                            "not_found" -> "not_found"
                            "validation_error" -> "invalid"
                            else -> "conflict"
                        }
                        SyncOperationResultDto(it.operationId, it.entityId, status, error)
                    },
                    snapshot = emptySnapshot,
                ),
            )
        } else {
            Response.error(forceStatus, "{}".toResponseBody("application/json".toMediaType()))
        }
    }
}
