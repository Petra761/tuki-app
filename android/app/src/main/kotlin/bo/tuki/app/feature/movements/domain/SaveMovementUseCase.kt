package bo.tuki.app.feature.movements.domain

import java.time.LocalDate
import kotlin.math.abs

const val MAX_MOVEMENT_CENTS: Long = 9_999_999_999
const val NOTE_MAX_LENGTH = 100

// Registra un movimiento o, con `movementId`, guarda los cambios de uno que ya existe.
// Revisa lo mismo que el backend antes de guardar: sin conexión, un dato inválido recién
// se rechazaría al sincronizar.
class SaveMovementUseCase(
    private val repository: MovementsRepository,
    private val today: () -> LocalDate = ::todayInBolivia,
) {
    suspend operator fun invoke(
        input: MovementInput,
        movementId: String? = null,
    ): SaveMovementResult {
        val clean = input.copy(note = input.note?.trim()?.ifEmpty { null })
        val error = when {
            clean.amountCents == 0L || abs(clean.amountCents) > MAX_MOVEMENT_CENTS ->
                MovementError.INVALID_AMOUNT

            (clean.note?.length ?: 0) > NOTE_MAX_LENGTH -> MovementError.NOTE_TOO_LONG

            clean.date > today() -> MovementError.FUTURE_DATE

            else -> null
        }
        return when {
            error != null -> SaveMovementResult.Rejected(error)
            movementId != null -> repository.update(movementId, clean)
            else -> repository.create(clean)
        }
    }
}
