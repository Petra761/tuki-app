package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiFormHeader
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.domain.MoneyCents
import org.koin.androidx.compose.koinViewModel

// Formulario de edición: saldo de solo lectura, nombre, categoría e includeInTotal.
// Archivar pide confirmación; cerrar con cambios pide descarte.
@Composable
fun EditAccountScreen(
    accountId: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditAccountViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val colors = TukiTheme.colors
    val nameFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(accountId) { viewModel.load(accountId) }
    LaunchedEffect(state.saved || state.archivedResult || state.discarded) {
        if (state.saved || state.archivedResult || state.discarded) onClose()
    }

    val amount = MoneyCents.format(state.balanceCents, stringResource(R.string.currency_symbol))

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        when {
            state.isLoading -> AccountFormLoading()

            state.loadError != null -> AccountFormLoadError(
                message = accountFormErrorText(state.loadError).orEmpty(),
                onRetry = { viewModel.load(accountId) },
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp),
            ) {
                TukiFormHeader(
                    title = stringResource(R.string.title_edit_account),
                    onClose = {
                        if (viewModel.onCloseRequested()) onClose()
                    },
                    closeContentDescription = stringResource(R.string.account_close_without_saving),
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TukiShapes.highlightCard)
                        .background(colors.highlight)
                        .border(0.5.dp, colors.border, TukiShapes.highlightCard)
                        .padding(18.dp),
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.account_balance_current),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryOnHighlight,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AutoFitAmount(
                            text = amount,
                            style = MaterialTheme.typography.displayMedium,
                            color = if (state.balanceCents < 0) {
                                colors.expenseOnHighlight
                            } else {
                                colors.textOnHighlight
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (state.archived) {
                    Text(
                        text = stringResource(R.string.account_archived_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                AccountNameField(
                    label = stringResource(R.string.account_name_label),
                    placeholder = namePlaceholder(state.kind),
                    value = state.name,
                    count = state.nameCount,
                    helperText = accountNameErrorText(state.nameError),
                    isError = state.nameError != null,
                    enabled = !state.isSaving && !state.archived,
                    focusRequester = nameFocus,
                    onValueChange = viewModel::onNameChanged,
                    onNext = { focusManager.clearFocus() },
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.account_category),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(modifier = Modifier.height(8.dp))
                AccountCategorySelector(
                    selectedKind = state.kind,
                    onSelect = viewModel::onKindChanged,
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.account_balance_readonly_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(12.dp))

                AccountIncludeInTotalSwitch(
                    checked = state.includeInTotal,
                    onCheckedChange = viewModel::onIncludeInTotalChanged,
                    enabled = !state.isSaving,
                )
                Spacer(modifier = Modifier.height(16.dp))

                AccountFormNotice(
                    text = accountFormErrorText(state.saveError).orEmpty(),
                    isError = state.saveError != null,
                )
                Spacer(modifier = Modifier.height(6.dp))
                AccountFormPrimaryButton(
                    text = stringResource(R.string.account_save),
                    looksEnabled = state.name.isNotBlank(),
                    enabled = !state.isSaving,
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.onSave()
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (!state.archived) {
                    TextButton(
                        onClick = viewModel::requestArchive,
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_archive),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = colors.expenseOnHighlight,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.account_archive),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.expenseOnHighlight,
                        )
                    }
                }
            }
        }

        if (state.isSaving) {
            AccountSavingOverlay(showSlowHint = state.showSlowSaveHint)
        }
    }

    if (state.showArchiveDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissArchiveDialog,
            shape = TukiShapes.dialog,
            containerColor = colors.background,
            title = {
                Text(
                    text = stringResource(R.string.account_archive_dialog_title, state.loadedName),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text,
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.account_archive_dialog_message,
                        MoneyCents.format(
                            state.balanceCents,
                            stringResource(R.string.currency_symbol),
                        ),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissArchiveDialog,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(text = stringResource(R.string.action_cancel), color = colors.text)
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmArchive,
                    shape = TukiShapes.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.lime,
                        contentColor = colors.textOnLime,
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(text = stringResource(R.string.account_archive_dialog_confirm))
                }
            },
        )
    }

    if (state.showDiscardDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDiscardDialog,
            shape = TukiShapes.dialog,
            containerColor = colors.background,
            title = {
                Text(
                    text = stringResource(R.string.account_discard_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.account_discard_dialog_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissDiscardDialog,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.account_discard_dialog_dismiss),
                        color = colors.text,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmDiscard,
                    shape = TukiShapes.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.lime,
                        contentColor = colors.textOnLime,
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(text = stringResource(R.string.account_discard_dialog_confirm))
                }
            },
        )
    }
}

@Composable
private fun AccountFormLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        androidx.compose.material3.CircularProgressIndicator(color = TukiTheme.colors.income)
    }
}

@Composable
private fun AccountFormLoadError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        AccountFormPrimaryButton(
            text = stringResource(R.string.action_retry),
            looksEnabled = true,
            enabled = true,
            onClick = onRetry,
            modifier = Modifier.heightIn(min = 48.dp),
        )
    }
}
