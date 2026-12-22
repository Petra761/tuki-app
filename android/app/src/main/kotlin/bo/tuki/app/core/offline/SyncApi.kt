package bo.tuki.app.core.offline

import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SyncApi {
    @GET("sync")
    suspend fun getSnapshot(): Response<SyncSnapshotDto>

    @POST("sync")
    suspend fun applyBatch(@Body request: SyncBatchRequestDto): Response<SyncBatchResponseDto>
}

@Serializable
data class SyncSnapshotDto(
    val serverTime: String,
    val accounts: List<SyncAccountDto>,
    val categories: List<SyncCategoryDto>,
    val movements: List<SyncMovementDto>,
)

@Serializable
data class SyncAccountDto(
    val id: String,
    val name: String,
    val kind: String,
    val initialBalanceCents: Long,
    val balanceCents: Long = 0L,
    val includeInTotal: Boolean,
    val archived: Boolean,
    val createdAt: String,
) {
    fun toEntity() = AccountEntity(
        id = id,
        name = name,
        kind = kind,
        initialBalanceCents = initialBalanceCents,
        includeInTotal = includeInTotal,
        archived = archived,
        createdAt = createdAt,
    )
}

@Serializable
data class SyncCategoryDto(
    val id: String,
    val name: String,
    val type: String,
    val icon: String,
    val monthMovementCount: Int = 0,
) {
    fun toEntity() = CategoryEntity(
        id = id,
        name = name,
        type = type,
        icon = icon,
        monthMovementCount = monthMovementCount,
    )
}

@Serializable
data class SyncMovementDto(
    val id: String,
    val type: String,
    val amountCents: Long,
    val date: String,
    val note: String? = null,
    val accountId: String,
    val accountName: String,
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
    val createdAt: String,
) {
    fun toEntity() = MovementEntity(
        id = id,
        type = type,
        amountCents = amountCents,
        date = date,
        note = note,
        accountId = accountId,
        accountName = accountName,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryIcon = categoryIcon,
        createdAt = createdAt,
    )
}

@Serializable
data class SyncOperationDto(
    val operationId: String,
    val entityType: String,
    val action: String,
    val entityId: String,
    val name: String? = null,
    val kind: String? = null,
    val initialBalanceCents: Long? = null,
    val includeInTotal: Boolean? = null,
    val type: String? = null,
    val icon: String? = null,
    val amountCents: Long? = null,
    val date: String? = null,
    val note: String? = null,
    val accountId: String? = null,
    val categoryId: String? = null,
)

@Serializable
data class SyncBatchRequestDto(val operations: List<SyncOperationDto>)

@Serializable
data class SyncOperationResultDto(
    val operationId: String,
    val entityId: String,
    val status: String,
    val errorCode: String? = null,
    val message: String? = null,
)

@Serializable
data class SyncBatchResponseDto(
    val results: List<SyncOperationResultDto>,
    val snapshot: SyncSnapshotDto,
)
