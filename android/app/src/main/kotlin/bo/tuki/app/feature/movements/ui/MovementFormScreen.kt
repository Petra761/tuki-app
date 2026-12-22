package bo.tuki.app.feature.movements.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.movements.domain.MovementError
import bo.tuki.app.feature.movements.domain.MovementType
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

// Ruta para registrar un movimiento, con el tipo elegido en la hoja del botón `+`.
// Lleva el nombre y no el enum: Navigation lo busca por el nombre de su clase, que
// cambia al minificar, y evitarlo pediría una anotación de Android en `domain`.
@Serializable
data class NewMovementRoute(val typeName: String, val rejectedId: String? = null) {
    constructor(type: MovementType) : this(type.name)
}

// Ruta para editar un movimiento. El tipo no cambia; va aparte para mostrar el título desde
// el primer momento.
@Serializable
data class EditMovementRoute(val movementId: String, val typeName: String)

private enum class OpenSheet { NONE, ACCOUNT, DATE }

// Registrar un gasto o un ingreso, o editarlo si llega `movementId`. Ocupa toda la pantalla, sin barra inferior. El teclado y
// Guardar quedan fijos; en pantallas bajas se desplaza lo que está entre el monto y el teclado.
@Composable
fun MovementFormScreen(
    typeName: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    movementId: String? = null,
    rejectedId: String? = null,
    viewModel: MovementFormViewModel = koinViewModel {
        parametersOf(typeName, movementId, rejectedId)
    },
) {
    val state by viewModel.uiState.collectAsState()
    var sheet by rememberSaveable { mutableStateOf(OpenSheet.NONE) }
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    var noteFocused by rememberSaveable { mutableStateOf(false) }
    val requestClose = { if (state.hasContent) askDiscard = true else onClose() }

    LaunchedEffect(state.isSaved) { if (state.isSaved) onClose() }
    BackHandler(onBack = requestClose)

    Column(modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        FormTopBar(state, onTypeChanged = viewModel::onTypeChanged, onClose = requestClose)
        // El monto queda fijo: se ve mientras se escribe aunque la pantalla sea baja.
        AmountHeader(state, Modifier.padding(horizontal = 16.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AccountAndDateChips(
                state = state,
                onAccount = { sheet = OpenSheet.ACCOUNT },
                onDate = { sheet = OpenSheet.DATE },
            )
            if (state.loadFailed) {
                LoadFailed(onRetry = viewModel::load)
            } else if (!state.isLoading) {
                CategoryGrid(state, onSelect = viewModel::onCategorySelected)
            }
            NoteRow(
                state = state,
                onNoteChanged = viewModel::onNoteChanged,
                onFocusChanged = { noteFocused = it },
                onRefund = viewModel::onRefundToggled,
            )
        }
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
            // Mientras se escribe la nota está abierto el teclado del sistema.
            if (!noteFocused) AmountKeypad(onChange = viewModel::onAmountChanged)
            SaveButton(state, onSave = viewModel::onSave)
            FormNotice(state)
        }
    }

    when (sheet) {
        OpenSheet.NONE -> Unit

        OpenSheet.ACCOUNT -> AccountSheet(
            state = state,
            onSelect = viewModel::onAccountSelected,
            onDismiss = { sheet = OpenSheet.NONE },
        )

        OpenSheet.DATE -> DateSheet(
            state = state,
            onSelect = viewModel::onDateSelected,
            onDismiss = { sheet = OpenSheet.NONE },
        )
    }
    if (askDiscard) {
        val title = if (state.isEditing) {
            R.string.movement_discard_changes_title
        } else {
            R.string.movement_discard_title
        }
        MovementConfirmDialog(
            title = stringResource(title),
            message = stringResource(R.string.movement_discard_message),
            confirmLabel = stringResource(R.string.movement_discard_confirm),
            dismissLabel = stringResource(R.string.movement_discard_dismiss),
            onConfirm = onClose,
            onDismiss = { askDiscard = false },
        )
    }
}

@Composable
private fun FormTopBar(
    state: MovementFormUiState,
    onTypeChanged: (MovementType) -> Unit,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 8.dp, end = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(onClick = onClose) {
            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.movement_close))
        }
        if (state.isEditing) {
            Text(
                text = stringResource(
                    when (state.type) {
                        MovementType.EXPENSE -> R.string.movement_edit_expense
                        MovementType.INCOME -> R.string.movement_edit_income
                    },
                ),
                modifier = Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
        } else {
            MovementTypeSelector(state.type, onTypeChanged, Modifier.weight(1f))
        }
    }
}

@Composable
private fun LoadFailed(onRetry: () -> Unit) {
    Text(
        text = stringResource(R.string.movement_load_error),
        modifier = Modifier.padding(top = 20.dp),
        color = TukiTheme.colors.textSecondary,
        textAlign = TextAlign.Center,
    )
    TextButton(onClick = onRetry) {
        Text(stringResource(R.string.action_retry), color = TukiTheme.colors.text)
    }
}

// Se ve apagado mientras falten datos, pero se puede tocar: así dice qué falta.
@Composable
private fun SaveButton(state: MovementFormUiState, onSave: () -> Unit) {
    val colors = TukiTheme.colors
    val ready = state.firstMissing == null
    Button(
        onClick = onSave,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp).heightIn(min = 52.dp),
        shape = TukiShapes.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (ready) colors.lime else colors.segmentTrack,
            contentColor = if (ready) colors.textOnLime else colors.textSecondary,
        ),
    ) {
        Text(stringResource(R.string.movement_save), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FormNotice(state: MovementFormUiState) {
    val text = when (state.missing) {
        MissingField.AMOUNT -> R.string.movement_missing_amount

        MissingField.ACCOUNT -> if (state.accounts.isEmpty()) {
            R.string.movement_no_accounts
        } else {
            R.string.movement_missing_account
        }

        MissingField.CATEGORY -> R.string.movement_missing_category

        null -> when (state.error) {
            MovementError.INVALID_AMOUNT -> R.string.movement_error_amount
            MovementError.NOTE_TOO_LONG -> R.string.movement_error_note
            MovementError.FUTURE_DATE -> R.string.movement_error_date
            MovementError.ACCOUNT_NOT_AVAILABLE -> R.string.movement_error_account
            MovementError.CATEGORY_NOT_AVAILABLE -> R.string.movement_error_category
            MovementError.NOT_FOUND -> R.string.movement_error_not_found
            MovementError.UNKNOWN -> R.string.movement_error_unknown
            null -> null
        }
    }
    // El espacio queda reservado para que el aviso no mueva el teclado.
    Text(
        text = text?.let { stringResource(it) }.orEmpty(),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .heightIn(min = 18.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = TukiTheme.colors.expenseOnHighlight,
        textAlign = TextAlign.Center,
    )
}
