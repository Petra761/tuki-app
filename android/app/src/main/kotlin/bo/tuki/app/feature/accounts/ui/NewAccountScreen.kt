package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiFormHeader
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountKind
import org.koin.androidx.compose.koinViewModel

// Formulario de nueva cuenta a pantalla completa: preview en vivo, categoría,
// nombre, sentido del saldo, monto e includeInTotal. Sin barra inferior ni FAB.
@Composable
fun NewAccountScreen(
    kind: AccountKind?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewAccountViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val colors = TukiTheme.colors
    val nameFocus = remember { FocusRequester() }
    val amountFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(kind) { viewModel.setInitialKind(kind) }
    LaunchedEffect(state.saved) {
        if (state.saved) onClose()
    }

    val isPerson = state.kind == AccountKind.PERSON
    val requiredName = state.attemptedSave && state.name.isBlank()
    val nameHelper = when {
        requiredName -> stringResource(R.string.account_error_name_required_save)
        else -> accountNameErrorText(state.nameError)
    }
    val notice = when {
        state.amountExceedsMax -> stringResource(R.string.account_amount_max)
        else -> accountFormErrorText(state.saveError)
    }

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp),
        ) {
            TukiFormHeader(
                title = stringResource(R.string.title_new_account),
                onClose = onClose,
                closeContentDescription = stringResource(R.string.account_close_without_saving),
            )

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                AccountTile(
                    account = previewAccount(state),
                    onOpen = {},
                    onEdit = {},
                    modifier = Modifier.width(150.dp),
                    preview = true,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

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
            Spacer(modifier = Modifier.height(16.dp))

            AccountNameField(
                label = stringResource(
                    if (isPerson) {
                        R.string.account_person_name_label
                    } else {
                        R.string.account_name_label
                    },
                ),
                placeholder = namePlaceholder(state.kind),
                value = state.name,
                count = state.nameCount,
                helperText = nameHelper,
                isError = requiredName || state.nameError != null,
                enabled = !state.isSaving,
                focusRequester = nameFocus,
                onValueChange = viewModel::onNameChanged,
                onNext = { amountFocus.requestFocus() },
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.account_initial_balance),
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(8.dp))
            AccountDirectionSelector(
                kind = state.kind,
                isPositiveValue = state.isPositive,
                onSelect = viewModel::onDirectionChanged,
            )
            Spacer(modifier = Modifier.height(8.dp))
            AccountAmountField(
                value = state.amountText,
                helperText = stringResource(
                    if (isPerson) {
                        R.string.account_person_amount_help
                    } else {
                        R.string.account_amount_help
                    },
                ),
                isError = state.amountExceedsMax,
                enabled = !state.isSaving,
                focusRequester = amountFocus,
                onValueChange = viewModel::onAmountChanged,
                onDone = {
                    focusManager.clearFocus()
                    viewModel.onSave()
                },
            )
            Spacer(modifier = Modifier.height(12.dp))

            AccountIncludeInTotalSwitch(
                checked = state.includeInTotal,
                onCheckedChange = viewModel::onIncludeInTotalChanged,
                enabled = !state.isSaving,
            )

            Spacer(modifier = Modifier.weight(1f, fill = false).height(16.dp))
            AccountFormNotice(
                text = notice.orEmpty(),
                isError = state.amountExceedsMax || state.saveError != null,
            )
            Spacer(modifier = Modifier.height(6.dp))
            AccountFormPrimaryButton(
                text = stringResource(R.string.account_save_account),
                looksEnabled = state.canSave,
                enabled = !state.isSaving,
                onClick = viewModel::onSave,
            )
        }

        if (state.isSaving) {
            AccountSavingOverlay(showSlowHint = state.showSlowSaveHint)
        }
    }
}

@Composable
private fun previewAccount(state: NewAccountUiState): Account {
    val amount = state.initialBalanceCents
    val fallback = stringResource(
        if (state.kind == AccountKind.PERSON) {
            R.string.account_preview_person
        } else {
            R.string.account_preview_generic
        },
    )
    return Account(
        id = "preview",
        name = state.name.ifBlank { fallback },
        kind = state.kind,
        initialBalanceCents = amount,
        balanceCents = amount,
        includeInTotal = state.includeInTotal,
        archived = false,
        createdAt = "",
    )
}
