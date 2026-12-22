package bo.tuki.app.feature.movements.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.core.offline.RejectedChanges
import bo.tuki.app.core.offline.SyncOperationDto
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.categories.domain.ManageCategories
import bo.tuki.app.feature.movements.domain.AmountInput
import bo.tuki.app.feature.movements.domain.Movement
import bo.tuki.app.feature.movements.domain.MovementError
import bo.tuki.app.feature.movements.domain.MovementInput
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.MovementsRepository
import bo.tuki.app.feature.movements.domain.NOTE_MAX_LENGTH
import bo.tuki.app.feature.movements.domain.SaveMovementResult
import bo.tuki.app.feature.movements.domain.SaveMovementUseCase
import bo.tuki.app.feature.movements.domain.todayInBolivia
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Formulario para registrar un gasto o un ingreso, para editarlo con `movementId` o, con
// `rejectedId`, para corregir uno que el servidor no aceptó.
class MovementFormViewModel(
    typeName: String,
    private val movementId: String? = null,
    private val rejectedId: String? = null,
    private val rejectedChanges: RejectedChanges? = null,
    private val listAccounts: ListAccountsUseCase,
    private val manageCategories: ManageCategories,
    private val repository: MovementsRepository,
    private val saveMovement: SaveMovementUseCase,
    today: LocalDate = todayInBolivia(),
    private val coroutineScope: CoroutineScope? = null,
) : ViewModel() {
    private val scope: CoroutineScope
        get() = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(
        MovementFormUiState(
            type = MovementType.valueOf(typeName),
            today = today,
            isEditing = movementId != null,
        ),
    )
    val uiState: StateFlow<MovementFormUiState> = _uiState.asStateFlow()

    // El movimiento que se guarda. Al corregir, el que ya existía si el cambio era una edición.
    private var savedId: String? = movementId

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, loadFailed = false) }
        scope.launch {
            val accounts = (listAccounts() as? AccountsResult.Success)?.value
            val categories = loadCategories()
            val original = movementId?.let { repository.observeById(it).first() }
            val draft = rejectedId?.let { rejectedChanges?.find(it)?.operation }
            savedId =
                movementId ?: draft?.entityId?.takeIf { repository.observeById(it).first() != null }
            val isMissing = movementId != null && original == null
            _uiState.update { state ->
                if (accounts == null || categories == null) {
                    state.copy(isLoading = false, loadFailed = true)
                } else {
                    val byDefault = accounts.firstOrNull { it.kind == AccountKind.CASH }
                        ?: accounts.firstOrNull()
                    val previousAccount = original?.accountId
                        ?: draft?.accountId?.takeIf { id -> accounts.any { it.id == id } }
                    val start = when {
                        original != null -> state.startingFrom(original)
                        draft != null -> state.startingFrom(draft, categories)
                        else -> state
                    }
                    start.copy(
                        isLoading = false,
                        accounts = accounts,
                        allCategories = categories,
                        accountId = state.accountId ?: previousAccount ?: byDefault?.id,
                        error = MovementError.NOT_FOUND.takeIf { isMissing },
                    )
                }
            }
        }
    }

    fun onTypeChanged(type: MovementType) {
        if (type == _uiState.value.type || movementId != null) return
        change { it.copy(type = type, categoryId = null, isRefund = false) }
    }

    fun onAmountChanged(transform: (AmountInput) -> AmountInput) =
        change { it.copy(amount = transform(it.amount)) }

    fun onRefundToggled() = change { it.copy(isRefund = !it.isRefund) }

    fun onAccountSelected(id: String) = change { it.copy(accountId = id) }

    fun onCategorySelected(id: String) = change { it.copy(categoryId = id) }

    fun onDateSelected(date: LocalDate) =
        change { if (date > it.today) it else it.copy(date = date) }

    fun onNoteChanged(note: String) = change { it.copy(note = note.take(NOTE_MAX_LENGTH)) }

    fun onSave() {
        val state = _uiState.value
        if (state.isSaving || state.isSaved || state.isLoading) return
        if (state.isEditing && state.original == null) {
            _uiState.update { it.copy(error = MovementError.NOT_FOUND) }
            return
        }
        val missing = state.firstMissing
        if (missing != null) {
            _uiState.update { it.copy(missing = missing) }
            return
        }
        val input = MovementInput(
            type = state.type,
            amountCents = state.amountCents,
            date = state.date,
            note = state.note,
            accountId = state.accountId ?: return,
            categoryId = state.categoryId ?: return,
        )
        _uiState.update { it.copy(isSaving = true, missing = null, error = null) }
        scope.launch {
            val error = save(input)
            _uiState.update { it.copy(isSaving = false, isSaved = error == null, error = error) }
        }
    }

    // Lo que se había escrito, sin la categoría si ya no está.
    private fun MovementFormUiState.startingFrom(
        draft: SyncOperationDto,
        categories: List<Category>,
    ): MovementFormUiState {
        val cents = draft.amountCents ?: 0L
        return copy(
            amount = AmountInput.of(cents),
            isRefund = cents < 0,
            date = draft.date?.let(LocalDate::parse)?.coerceAtMost(today) ?: today,
            categoryId = draft.categoryId?.takeIf { id -> categories.any { it.id == id } },
            note = draft.note.orEmpty(),
        )
    }

    // Al editar carga lo guardado, salvo que ya se haya cargado antes de un reintento.
    private fun MovementFormUiState.startingFrom(movement: Movement): MovementFormUiState =
        if (original != null) {
            this
        } else {
            copy(
                original = movement,
                type = movement.type,
                amount = AmountInput.of(movement.amountCents),
                isRefund = movement.amountCents < 0,
                date = movement.date,
                categoryId = movement.categoryId,
                note = movement.note.orEmpty(),
            )
        }

    // Cada cambio borra el aviso anterior: ya no describe lo que hay en pantalla.
    private fun change(transform: (MovementFormUiState) -> MovementFormUiState) {
        _uiState.update { transform(it).copy(missing = null, error = null) }
    }

    private suspend fun save(input: MovementInput): MovementError? = try {
        val error = (saveMovement(input, savedId) as? SaveMovementResult.Rejected)?.error
        if (error == null && rejectedId != null) rejectedChanges?.discard(rejectedId)
        error
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        MovementError.UNKNOWN
    }

    private suspend fun loadCategories(): List<Category>? = try {
        manageCategories.list()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}
