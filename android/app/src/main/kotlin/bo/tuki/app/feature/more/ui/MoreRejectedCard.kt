package bo.tuki.app.feature.more.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.offline.RejectedChange
import bo.tuki.app.core.offline.RejectedReason
import bo.tuki.app.core.offline.RenameResult
import bo.tuki.app.core.offline.SyncOperationDto
import bo.tuki.app.feature.accounts.domain.AccountInputValidator
import bo.tuki.app.feature.movements.domain.todayInBolivia
import bo.tuki.app.feature.movements.ui.MovementConfirmDialog
import bo.tuki.app.feature.movements.ui.dayLabel
import bo.tuki.app.feature.movements.ui.moneyText
import java.time.LocalDate
import kotlinx.coroutines.launch

// Cambios que el servidor no aceptó. Cada uno dice por qué y se corrige o se descarta.
@Composable
internal fun MoreRejectedCard(
    changes: List<RejectedChange>,
    onFixMovement: (RejectedChange) -> Unit,
    onRename: suspend (RejectedChange, String) -> RenameResult,
    onDiscard: (RejectedChange) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val shape = RoundedCornerShape(22.dp)
    var renamingId by rememberSaveable { mutableStateOf<String?>(null) }
    var discardingId by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, shape)
            .border(1.dp, colors.expenseLarge, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.sync_rejected_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleSmall,
            color = colors.text,
        )
        changes.forEachIndexed { index, change ->
            if (index > 0) HorizontalDivider(thickness = 0.5.dp, color = colors.border)
            RejectedRow(
                change = change,
                onFix = {
                    if (change.isMovement) onFixMovement(change) else renamingId = change.id
                },
                onDiscard = { discardingId = change.id },
            )
        }
    }

    changes.firstOrNull { it.id == renamingId }?.let { change ->
        RenameDialog(
            initialName = change.operation.name.orEmpty(),
            onRename = { onRename(change, it) },
            onDismiss = { renamingId = null },
        )
    }
    changes.firstOrNull { it.id == discardingId }?.let { change ->
        MovementConfirmDialog(
            title = stringResource(R.string.sync_rejected_discard_title),
            message = stringResource(
                R.string.sync_rejected_discard_message,
                rejectedTitle(change.operation),
            ),
            confirmLabel = stringResource(R.string.sync_rejected_discard),
            dismissLabel = stringResource(R.string.action_cancel),
            onConfirm = {
                discardingId = null
                onDiscard(change)
            },
            onDismiss = { discardingId = null },
        )
    }
}

@Composable
private fun RejectedRow(change: RejectedChange, onFix: () -> Unit, onDiscard: () -> Unit) {
    val colors = TukiTheme.colors
    Column {
        Text(
            text = rejectedTitle(change.operation),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.text,
        )
        Text(
            text = stringResource(
                when (change.reason) {
                    RejectedReason.DUPLICATE_NAME -> R.string.sync_rejected_duplicate
                    RejectedReason.CATEGORY_IN_USE -> R.string.sync_rejected_in_use
                    RejectedReason.NOT_FOUND -> R.string.sync_rejected_not_found
                    RejectedReason.INVALID -> R.string.sync_rejected_invalid
                },
            ),
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (change.isMovement || change.canRename) {
                TextButton(onClick = onFix, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.sync_rejected_fix), color = colors.income)
                }
            }
            TextButton(onClick = onDiscard, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.sync_rejected_discard), color = colors.textSecondary)
            }
        }
    }
}

// "Gasto · − Bs 40,00 · Hoy" o "Cuenta · Banco".
@Composable
private fun rejectedTitle(operation: SyncOperationDto): String {
    val parts = if (operation.entityType == "movement") {
        val isIncome = operation.type == "income"
        val cents = operation.amountCents ?: 0L
        listOf(
            stringResource(if (isIncome) R.string.movement_income else R.string.movement_expense),
            moneyText(if (isIncome) cents else -cents, withPlus = true),
            operation.date?.let { dayLabel(LocalDate.parse(it), todayInBolivia()) },
        )
    } else {
        val isAccount = operation.entityType == "account"
        listOf(
            stringResource(
                if (isAccount) R.string.sync_rejected_account else R.string.sync_rejected_category,
            ),
            operation.name,
        )
    }
    return parts.filterNotNull().joinToString(" · ")
}

@Composable
private fun RenameDialog(
    initialName: String,
    onRename: suspend (String) -> RenameResult,
    onDismiss: () -> Unit,
) {
    val colors = TukiTheme.colors
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf(initialName) }
    var error by rememberSaveable { mutableStateOf<RenameResult?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = TukiShapes.dialog,
        containerColor = colors.background,
        title = {
            Text(
                text = stringResource(R.string.sync_rejected_rename_title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it.take(AccountInputValidator.NAME_MAX_LENGTH)
                    error = null
                },
                label = { Text(stringResource(R.string.sync_rejected_rename_label)) },
                singleLine = true,
                isError = error != null,
                supportingText = when (error) {
                    RenameResult.NAME_TAKEN -> R.string.sync_rejected_name_taken
                    RenameResult.EMPTY_NAME -> R.string.sync_rejected_name_empty
                    else -> null
                }?.let { { Text(stringResource(it)) } },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                ),
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_cancel), color = colors.text)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        val result = onRename(name)
                        if (result == RenameResult.DONE) onDismiss() else error = result
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp),
                shape = TukiShapes.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.lime,
                    contentColor = colors.textOnLime,
                ),
            ) { Text(stringResource(R.string.sync_rejected_rename_save)) }
        },
    )
}
