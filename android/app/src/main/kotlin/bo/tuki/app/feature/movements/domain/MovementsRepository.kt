package bo.tuki.app.feature.movements.domain

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

enum class MovementError {
    INVALID_AMOUNT,
    NOTE_TOO_LONG,
    FUTURE_DATE,
    ACCOUNT_NOT_AVAILABLE,
    CATEGORY_NOT_AVAILABLE,
    UNKNOWN,
}

sealed interface SaveMovementResult {
    data class Saved(val id: String) : SaveMovementResult

    data class Rejected(val error: MovementError) : SaveMovementResult
}

interface MovementsRepository {
    // Del más reciente al más antiguo; vuelve a emitir cuando algo cambia. Sin `accountId`
    // no incluye los de cuentas archivadas, igual que GET /movements.
    fun observe(from: LocalDate, to: LocalDate, accountId: String? = null): Flow<List<Movement>>

    suspend fun create(input: MovementInput): SaveMovementResult
}
