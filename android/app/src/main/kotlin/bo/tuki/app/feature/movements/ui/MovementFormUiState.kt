package bo.tuki.app.feature.movements.ui

import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.movements.domain.AmountInput
import bo.tuki.app.feature.movements.domain.Movement
import bo.tuki.app.feature.movements.domain.MovementError
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.domain.balanceEffect
import java.time.LocalDate

// Lo que falta para poder guardar, en el orden en que se le pide a la persona.
enum class MissingField { AMOUNT, ACCOUNT, CATEGORY }

data class MovementFormUiState(
    val type: MovementType,
    val today: LocalDate,
    // Al editar, el movimiento tal como estaba guardado.
    val original: Movement? = null,
    val isEditing: Boolean = false,
    val date: LocalDate = today,
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val amount: AmountInput = AmountInput(),
    // Reembolso (gasto) o devolución (ingreso): invierte el signo.
    val isRefund: Boolean = false,
    val accounts: List<Account> = emptyList(),
    val allCategories: List<Category> = emptyList(),
    val accountId: String? = null,
    val categoryId: String? = null,
    val note: String = "",
    // Se llena al tocar Guardar sin tener todo.
    val missing: MissingField? = null,
    val error: MovementError? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
) {
    val account: Account? get() = accounts.firstOrNull { it.id == accountId }
    val categories: List<Category> get() = allCategories.filter { it.type == type }
    val amountCents: Long get() = if (isRefund) -amount.cents else amount.cents
    val balanceEffectCents: Long get() = balanceEffect(type, amountCents)

    // El saldo actual ya incluye el movimiento que se edita: primero se descuenta.
    val balanceAfterCents: Long?
        get() = account?.let { account ->
            val previous = original?.takeIf { it.accountId == account.id }?.balanceEffectCents ?: 0L
            account.balanceCents - previous + balanceEffectCents
        }

    val firstMissing: MissingField?
        get() = when {
            amount.cents == 0L -> MissingField.AMOUNT
            account == null -> MissingField.ACCOUNT
            categoryId == null -> MissingField.CATEGORY
            else -> null
        }

    // Cerrar pide confirmar solo si se perdería algo escrito.
    val hasContent: Boolean
        get() = original?.let { isDifferentFrom(it) }
            ?: (amount.cents != 0L || categoryId != null || note.isNotBlank())

    private fun isDifferentFrom(movement: Movement): Boolean =
        amountCents != movement.amountCents ||
            date != movement.date ||
            accountId != movement.accountId ||
            categoryId != movement.categoryId ||
            note.trim() != movement.note.orEmpty()
}
