package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme

// Campo de línea simple con contador y ayuda o error debajo, sin mover el contenido.
@Composable
internal fun AccountNameField(
    label: String,
    placeholder: String,
    value: String,
    count: Int,
    helperText: String?,
    isError: Boolean,
    enabled: Boolean,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    var isFocused by remember { mutableStateOf(false) }
    val lineColor = when {
        isError -> colors.expenseOnHighlight
        isFocused -> colors.income
        else -> colors.textSecondary
    }
    val stroke = if (isError || isFocused) 3.dp else 1.5.dp

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.account_name_counter, count),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .drawBehind {
                    val px = stroke.toPx()
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, size.height - px / 2f),
                        end = Offset(size.width, size.height - px / 2f),
                        strokeWidth = px,
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                            fontSize = 17.sp,
                            color = colors.textSecondary,
                        ),
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 17.sp,
                        color = colors.text,
                    ),
                    cursorBrush = SolidColor(colors.income),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { onNext() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFocused = it.isFocused },
                )
            }
        }
        AccountFieldHelper(text = helperText, isError = isError)
    }
}

// Campo de monto con prefijo fijo. El punto se normaliza a coma en el ViewModel.
@Composable
internal fun AccountAmountField(
    value: String,
    helperText: String,
    isError: Boolean,
    enabled: Boolean,
    focusRequester: FocusRequester,
    onValueChange: (String, Boolean) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    var isFocused by remember { mutableStateOf(false) }
    val stroke = if (isError || isFocused) 3.dp else 1.5.dp
    val lineColor = when {
        isError -> colors.expenseOnHighlight
        isFocused -> colors.income
        else -> colors.textSecondary
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .drawBehind {
                    val px = stroke.toPx()
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, size.height - px / 2f),
                        end = Offset(size.width, size.height - px / 2f),
                        strokeWidth = px,
                    )
                },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.currency_symbol),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.text,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.account_amount_placeholder),
                            style = TextStyle(
                                fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                                fontSize = 28.sp,
                                color = colors.textSecondary,
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = { text ->
                            onValueChange(text, text.length > value.length + 1)
                        },
                        enabled = enabled,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.text,
                            textAlign = TextAlign.End,
                        ),
                        cursorBrush = SolidColor(colors.income),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { onDone() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .onFocusChanged { isFocused = it.isFocused },
                    )
                }
            }
        }
        AccountFieldHelper(text = helperText, isError = isError)
    }
}

@Composable
private fun AccountFieldHelper(text: String?, isError: Boolean) {
    val colors = TukiTheme.colors
    Text(
        text = text.orEmpty(),
        style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = if (isError) FontWeight.Medium else FontWeight.Normal,
        ),
        color = if (isError) colors.expenseOnHighlight else colors.textSecondary,
        modifier = Modifier
            .defaultMinSize(minHeight = 16.dp)
            .semantics {
                if (isError && text != null) liveRegion = LiveRegionMode.Polite
            },
    )
}

@Composable
internal fun AccountIncludeInTotalSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(enabled = enabled) { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.account_include_in_total),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.text,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.lime,
                checkedTrackColor = colors.track,
            ),
        )
    }
}

@Composable
internal fun AccountFormPrimaryButton(
    text: String,
    looksEnabled: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = TukiShapes.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (looksEnabled) colors.lime else colors.segmentTrack,
            contentColor = if (looksEnabled) colors.textOnLime else colors.textSecondary,
            disabledContainerColor = colors.segmentTrack,
            disabledContentColor = colors.textSecondary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
internal fun AccountFormNotice(text: String, isError: Boolean, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = if (isError) colors.expenseOnHighlight else colors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 18.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

// Cubre la pantalla mientras guarda; el aviso aparece recién a los 8 segundos.
@Composable
internal fun AccountSavingOverlay(showSlowHint: Boolean, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background.copy(alpha = 0.94f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = colors.income)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.account_saving),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.text,
            )
            if (showSlowHint) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.account_saving_slow),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }
        }
    }
}

@Composable
internal fun accountNameErrorText(error: AccountNameError?): String? = when (error) {
    AccountNameError.REQUIRED -> stringResource(R.string.account_error_name_required_short)
    AccountNameError.TOO_LONG -> stringResource(R.string.account_error_name_too_long)
    AccountNameError.DUPLICATE -> stringResource(R.string.account_error_duplicate_name)
    null -> null
}

@Composable
internal fun accountFormErrorText(error: AccountFormError?): String? = when (error) {
    AccountFormError.VALIDATION -> stringResource(R.string.account_error_validation)
    AccountFormError.DUPLICATE_NAME -> stringResource(R.string.account_error_duplicate_name)
    AccountFormError.NOT_FOUND -> stringResource(R.string.account_error_not_found)
    AccountFormError.NETWORK -> stringResource(R.string.account_error_network)
    AccountFormError.SERVICE_UNAVAILABLE -> stringResource(R.string.account_error_service)
    AccountFormError.UNKNOWN -> stringResource(R.string.account_error_unknown)
    null -> null
}
