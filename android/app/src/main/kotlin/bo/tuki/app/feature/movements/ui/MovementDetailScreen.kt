package bo.tuki.app.feature.movements.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import bo.tuki.app.feature.accounts.ui.AutoFitAmount
import bo.tuki.app.feature.categories.ui.categoryIconImage
import bo.tuki.app.feature.movements.domain.Movement
import bo.tuki.app.feature.movements.domain.MovementType
import java.time.LocalDate
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

// Ruta del detalle, que se abre al tocar un movimiento en Inicio o en Movimientos.
@Serializable
data class MovementDetailRoute(val movementId: String)

@Composable
fun MovementDetailScreen(
    movementId: String,
    onBack: () -> Unit,
    onEdit: (Movement) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MovementDetailViewModel = koinViewModel { parametersOf(movementId) },
) {
    val state by viewModel.uiState.collectAsState()
    var askDelete by rememberSaveable { mutableStateOf(false) }
    val movement = state.movement

    LaunchedEffect(state.isDeleted) { if (state.isDeleted) onBack() }

    Column(modifier.fillMaxSize().navigationBarsPadding()) {
        DetailTopBar(movement?.type, onBack)
        when {
            state.isNotFound -> CenteredMessage(
                title = stringResource(R.string.movement_not_found_title),
                message = stringResource(R.string.movement_not_found_message),
                icon = R.drawable.ic_help_circle,
            )

            movement != null -> DetailContent(
                movement = movement,
                state = state,
                onEdit = { onEdit(movement) },
                onDelete = { askDelete = true },
            )
        }
    }

    if (askDelete && movement != null) {
        MovementConfirmDialog(
            title = stringResource(R.string.movement_delete_title),
            message = stringResource(R.string.movement_delete_message, movement.accountName),
            confirmLabel = stringResource(R.string.movement_delete_confirm),
            dismissLabel = stringResource(R.string.action_cancel),
            onConfirm = {
                askDelete = false
                viewModel.onDelete()
            },
            onDismiss = { askDelete = false },
        )
    }
}

@Composable
private fun DetailTopBar(type: MovementType?, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 8.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_arrow_left), stringResource(R.string.action_back))
        }
        Text(
            text = stringResource(
                when (type) {
                    MovementType.EXPENSE -> R.string.movement_expense
                    MovementType.INCOME -> R.string.movement_income
                    null -> R.string.movement_title
                },
            ),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun DetailContent(
    movement: Movement,
    state: MovementDetailUiState,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AmountSummary(movement)
        DetailRows(movement, state.today)
        DetailActions(state, onEdit, onDelete)
    }
}

@Composable
private fun AmountSummary(movement: Movement) {
    val effect = movement.balanceEffectCents
    val tint = movementTint(effect)
    Box(
        modifier = Modifier.size(64.dp).background(tint.copy(alpha = 0.14f), TukiShapes.tile),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(categoryIconImage(movement.categoryIcon)),
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            tint = tint,
        )
    }
    AutoFitAmount(
        text = moneyText(effect, withPlus = true),
        style = MaterialTheme.typography.displayMedium,
        color = tint,
        modifier = Modifier.padding(top = 12.dp),
        textAlign = TextAlign.Center,
    )
    if (movement.amountCents < 0) {
        Text(
            text = stringResource(
                when (movement.type) {
                    MovementType.EXPENSE -> R.string.movement_refund_expense
                    MovementType.INCOME -> R.string.movement_refund_income
                },
            ),
            style = MaterialTheme.typography.bodySmall,
            color = TukiTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun DetailRows(movement: Movement, today: LocalDate) {
    Column(Modifier.padding(top = 20.dp)) {
        DetailRow(
            icon = R.drawable.ic_category,
            label = stringResource(R.string.movement_category),
            value = movement.categoryName,
        )
        DetailRow(
            icon = R.drawable.ic_wallet,
            label = stringResource(R.string.movement_account),
            value = movement.accountName,
        )
        DetailRow(
            icon = R.drawable.ic_calendar,
            label = stringResource(R.string.movement_date),
            value = dayLabel(movement.date, today),
        )
        if (movement.note != null) {
            DetailRow(
                icon = R.drawable.ic_note,
                label = stringResource(R.string.movement_note_label),
                value = movement.note,
            )
        }
    }
}

@Composable
private fun DetailRow(@DrawableRes icon: Int, label: String, value: String) {
    val colors = TukiTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(20.dp), tint = colors.textSecondary)
        Text(label, color = colors.textSecondary)
        // La nota puede ocupar varias líneas: aquí se lee completa.
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
        )
    }
    HorizontalDivider(thickness = 0.5.dp, color = colors.border)
}

@Composable
private fun DetailActions(state: MovementDetailUiState, onEdit: () -> Unit, onDelete: () -> Unit) {
    val colors = TukiTheme.colors
    Button(
        onClick = onEdit,
        enabled = !state.isDeleting,
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp).heightIn(min = 52.dp),
        shape = TukiShapes.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.lime,
            contentColor = colors.textOnLime,
        ),
    ) {
        Icon(painterResource(R.drawable.ic_pencil), null, Modifier.size(20.dp))
        Text(
            text = stringResource(R.string.movement_edit),
            modifier = Modifier.padding(start = 8.dp),
            fontWeight = FontWeight.Bold,
        )
    }
    TextButton(
        onClick = onDelete,
        enabled = !state.isDeleting,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 48.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_trash),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = colors.expenseOnHighlight,
        )
        Text(
            text = stringResource(R.string.movement_delete),
            modifier = Modifier.padding(start = 8.dp),
            color = colors.expenseOnHighlight,
            fontWeight = FontWeight.SemiBold,
        )
    }
    if (state.deleteFailed) {
        Text(
            text = stringResource(R.string.movement_delete_error),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodySmall,
            color = colors.expenseOnHighlight,
            textAlign = TextAlign.Center,
        )
    }
}
