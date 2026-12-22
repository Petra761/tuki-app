package bo.tuki.app.feature.movements.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.movements.domain.Movement
import bo.tuki.app.feature.movements.domain.MovementsRepository
import bo.tuki.app.feature.movements.domain.todayInBolivia
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MovementDetailUiState(
    val today: LocalDate,
    val movement: Movement? = null,
    val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val deleteFailed: Boolean = false,
) {
    val isNotFound: Boolean get() = !isLoading && movement == null
}

// Detalle de un movimiento. Observa la base local: al volver de editar ya muestra lo nuevo.
class MovementDetailViewModel(
    private val movementId: String,
    private val repository: MovementsRepository,
    today: LocalDate = todayInBolivia(),
    private val coroutineScope: CoroutineScope? = null,
) : ViewModel() {
    private val scope: CoroutineScope
        get() = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(MovementDetailUiState(today = today))
    val uiState: StateFlow<MovementDetailUiState> = _uiState.asStateFlow()

    init {
        scope.launch {
            repository.observeById(movementId).collect { movement ->
                _uiState.update {
                    // Mientras se elimina, conserva lo que se ve para no mostrar "no encontrado".
                    if (it.isDeleting) it else it.copy(movement = movement, isLoading = false)
                }
            }
        }
    }

    fun onDelete() {
        val state = _uiState.value
        if (state.isDeleting || state.movement == null) return
        _uiState.update { it.copy(isDeleting = true, deleteFailed = false) }
        scope.launch {
            try {
                repository.delete(movementId)
                _uiState.update { it.copy(isDeleted = true) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(isDeleting = false, deleteFailed = true) }
            }
        }
    }
}
