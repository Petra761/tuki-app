package bo.tuki.app.feature.auth.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.auth.domain.AuthBannerError
import bo.tuki.app.feature.auth.domain.AuthField
import bo.tuki.app.feature.auth.domain.AuthFormValidator
import bo.tuki.app.feature.auth.domain.AuthMode
import kotlinx.serialization.Serializable

// Ruta de la pantalla de acceso con correo (entrar y crear cuenta).
@Serializable
data object EmailAuthRoute

@Composable
fun EmailAuthRouteScreen(
    onBack: () -> Unit,
    onAuthenticated: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EmailAuthViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val nameFocus = remember { FocusRequester() }
    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val confirmFocus = remember { FocusRequester() }

    val handleSubmit: () -> Unit = {
        when (viewModel.onSubmit()) {
            AuthField.NAME -> nameFocus.requestFocus()
            AuthField.EMAIL -> emailFocus.requestFocus()
            AuthField.PASSWORD -> passwordFocus.requestFocus()
            AuthField.CONFIRM_PASSWORD -> confirmFocus.requestFocus()
            null -> onAuthenticated()
        }
    }

    EmailAuthScreen(
        state = state,
        nameFocus = nameFocus,
        emailFocus = emailFocus,
        passwordFocus = passwordFocus,
        confirmFocus = confirmFocus,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onSwitchMode = viewModel::onSwitchMode,
        onGoogleClick = { viewModel.onProviderClick(AuthNotice.GOOGLE) },
        onGithubClick = { viewModel.onProviderClick(AuthNotice.GITHUB) },
        onRetryClick = viewModel::onRetryClick,
        onSubmit = handleSubmit,
        modifier = modifier,
    )
}

// Pantalla de acceso y registro con correo, fiel al prototipo correo.html.
@Composable
fun EmailAuthScreen(
    state: EmailAuthUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSwitchMode: (AuthMode) -> Unit,
    onGoogleClick: () -> Unit,
    onGithubClick: () -> Unit,
    onRetryClick: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    nameFocus: FocusRequester = remember { FocusRequester() },
    emailFocus: FocusRequester = remember { FocusRequester() },
    passwordFocus: FocusRequester = remember { FocusRequester() },
    confirmFocus: FocusRequester = remember { FocusRequester() },
) {
    val colors = TukiTheme.colors
    val isDark = colors.background.luminance() < 0.5f
    val markerColor = if (isDark) colors.segmentThumb else colors.lime
    val isRegister = state.isRegister

    val noticeText = when (state.notice) {
        AuthNotice.NONE -> ""

        AuthNotice.GOOGLE -> stringResource(
            R.string.auth_provider_notice,
            stringResource(R.string.auth_provider_google),
        )

        AuthNotice.GITHUB -> stringResource(
            R.string.auth_provider_notice,
            stringResource(R.string.auth_provider_github),
        )

        AuthNotice.RETRY -> stringResource(R.string.auth_retry_notice)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .clipToBounds(),
    ) {
        // Isotipo decorativo grande saliendo por la esquina superior derecha.
        Image(
            painter = painterResource(R.drawable.tuki_logo_color),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(if (isRegister) 168.dp else 200.dp)
                .offset(
                    x = if (isRegister) 80.dp else 92.dp,
                    y = if (isRegister) (-46).dp else (-40).dp,
                )
                .graphicsLayer { rotationZ = -12f },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 18.dp),
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Botón de volver (48 dp de área táctil).
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .offset(x = (-8).dp)
                    .size(48.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = stringResource(R.string.action_back),
                    tint = colors.text,
                    modifier = Modifier.size(21.dp),
                )
            }

            Spacer(modifier = Modifier.height(if (isRegister) 34.dp else 40.dp))

            val titlePrefixRes = if (isRegister) {
                R.string.auth_register_title_prefix
            } else {
                R.string.auth_login_title_prefix
            }
            val titleHighlightRes = if (isRegister) {
                R.string.auth_register_title_highlight
            } else {
                R.string.auth_login_title_highlight
            }
            HighlightedTitle(
                prefix = stringResource(titlePrefixRes),
                highlighted = stringResource(titleHighlightRes),
                breakLine = !isRegister,
                markerColor = markerColor,
                modifier = Modifier.semantics { heading() },
            )

            if (!isRegister) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.auth_login_subtitle),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = colors.textSecondary,
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Campo nombre (solo en modo crear cuenta).
            if (isRegister) {
                val nameErrorText = if (state.isNameError) {
                    stringResource(R.string.auth_error_name_required)
                } else {
                    ""
                }
                Spacer(modifier = Modifier.height(10.dp))
                AuthUnderlineField(
                    label = stringResource(R.string.auth_field_name),
                    value = state.name,
                    onValueChange = onNameChange,
                    placeholder = stringResource(R.string.auth_field_name_placeholder),
                    isError = state.isNameError,
                    errorDescription = nameErrorText.ifEmpty { null },
                    focusRequester = nameFocus,
                    compact = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { emailFocus.requestFocus() },
                    ),
                )
                FieldNote(text = nameErrorText, isError = state.isNameError, compact = true)
            }

            // Campo correo.
            val emailErrorText = if (state.isEmailError) {
                stringResource(R.string.auth_error_email_invalid)
            } else {
                ""
            }
            Spacer(modifier = Modifier.height(10.dp))
            AuthUnderlineField(
                label = stringResource(R.string.auth_field_email),
                value = state.email,
                onValueChange = onEmailChange,
                placeholder = stringResource(R.string.auth_field_email_placeholder),
                isError = state.isEmailError,
                errorDescription = emailErrorText.ifEmpty { null },
                focusRequester = emailFocus,
                compact = isRegister,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { passwordFocus.requestFocus() },
                ),
                trailing = {
                    if (state.isEmailValid) {
                        Icon(
                            painter = painterResource(R.drawable.ic_circle_check),
                            contentDescription = null,
                            tint = colors.income,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(21.dp),
                        )
                    }
                },
            )
            FieldNote(text = emailErrorText, isError = state.isEmailError, compact = isRegister)

            // Campo contraseña.
            val passwordNoteText = when {
                isRegister && state.remainingPasswordChars > 0 -> {
                    if (state.password.isEmpty()) {
                        stringResource(R.string.auth_password_min_length)
                    } else {
                        pluralStringResource(
                            R.plurals.auth_password_chars_remaining,
                            state.remainingPasswordChars,
                            state.remainingPasswordChars,
                        )
                    }
                }

                isRegister -> stringResource(R.string.auth_password_ready)

                state.isPasswordError -> stringResource(R.string.auth_error_password_required)

                else -> ""
            }
            if (isRegister) {
                Spacer(modifier = Modifier.height(10.dp))
            }
            AuthUnderlineField(
                label = stringResource(R.string.auth_field_password),
                value = state.password,
                onValueChange = onPasswordChange,
                placeholder = "",
                isError = state.isPasswordError,
                errorDescription = if (state.isPasswordError) passwordNoteText else null,
                focusRequester = passwordFocus,
                compact = isRegister,
                isPassword = true,
                passwordVisible = state.passwordVisible,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (isRegister) ImeAction.Next else ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { confirmFocus.requestFocus() },
                    onDone = { onSubmit() },
                ),
                trailing = {
                    val eyeIcon = if (state.passwordVisible) {
                        R.drawable.ic_eye_off
                    } else {
                        R.drawable.ic_eye
                    }
                    val eyeDesc = if (state.passwordVisible) {
                        R.string.auth_hide_password
                    } else {
                        R.string.auth_show_password
                    }
                    IconButton(
                        onClick = onTogglePasswordVisibility,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            painter = painterResource(eyeIcon),
                            contentDescription = stringResource(eyeDesc),
                            tint = colors.textSecondary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                },
            )

            if (isRegister) {
                Spacer(modifier = Modifier.height(8.dp))
                PasswordStrengthMeter(filledCount = state.password.length)
            }
            FieldNote(
                text = passwordNoteText,
                isError = state.isPasswordError,
                compact = isRegister,
            )

            // Campo confirmar contraseña (solo en modo crear cuenta).
            if (isRegister) {
                val confirmNoteText = when {
                    state.isConfirmPasswordError && state.confirmPassword.isNotEmpty() ->
                        stringResource(R.string.auth_error_password_mismatch)

                    state.isConfirmPasswordError ->
                        stringResource(R.string.auth_error_password_confirm_required)

                    state.passwordsMatch ->
                        stringResource(R.string.auth_password_match)

                    else -> ""
                }
                Spacer(modifier = Modifier.height(10.dp))
                AuthUnderlineField(
                    label = stringResource(R.string.auth_field_confirm_password),
                    value = state.confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    placeholder = "",
                    isError = state.isConfirmPasswordError,
                    errorDescription = if (state.isConfirmPasswordError) confirmNoteText else null,
                    focusRequester = confirmFocus,
                    compact = true,
                    isPassword = true,
                    passwordVisible = state.passwordVisible,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onSubmit() },
                    ),
                )
                FieldNote(
                    text = confirmNoteText,
                    isError = state.isConfirmPasswordError,
                    isSuccess = state.passwordsMatch,
                    compact = true,
                )
            }

            // Caja de error general (credenciales, sin conexión o correo repetido).
            if (state.bannerError != null) {
                Spacer(modifier = Modifier.height(14.dp))
                AuthErrorBanner(
                    error = state.bannerError,
                    onRetry = onRetryClick,
                    onGoToLogin = { onSwitchMode(AuthMode.LOGIN) },
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Botón principal con flecha circular oscura.
            Button(
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp),
                shape = TukiShapes.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.lime,
                    contentColor = colors.textOnLime,
                ),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    end = 8.dp,
                    top = 8.dp,
                    bottom = 8.dp,
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val submitRes = if (isRegister) {
                        R.string.auth_submit_register
                    } else {
                        R.string.auth_submit_login
                    }
                    Text(
                        text = stringResource(submitRes),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(colors.textOnLime, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_right),
                            contentDescription = null,
                            tint = colors.lime,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(14.dp))

            // Pie: botones sociales (solo en entrar) y cambio de modo.
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!isRegister) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = colors.border,
                        )
                        Text(
                            text = stringResource(R.string.auth_or_continue_with),
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = colors.border,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val googleLabel = stringResource(R.string.auth_provider_google)
                        val githubLabel = stringResource(R.string.auth_provider_github)
                        val googleDesc = stringResource(R.string.auth_continue_google)
                        val githubDesc = stringResource(R.string.auth_continue_github)
                        AuthProviderButton(
                            text = googleLabel,
                            iconRes = R.drawable.ic_brand_google,
                            onClick = onGoogleClick,
                            minHeight = 52.dp,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { contentDescription = googleDesc },
                        )
                        AuthProviderButton(
                            text = githubLabel,
                            iconRes = R.drawable.ic_brand_github,
                            onClick = onGithubClick,
                            minHeight = 52.dp,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { contentDescription = githubDesc },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    val promptRes = if (isRegister) {
                        R.string.auth_has_account_prompt
                    } else {
                        R.string.auth_no_account_prompt
                    }
                    val switchRes = if (isRegister) {
                        R.string.auth_switch_to_login
                    } else {
                        R.string.auth_switch_to_register
                    }
                    Text(
                        text = stringResource(promptRes),
                        fontSize = 14.sp,
                        color = colors.textSecondary,
                    )
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(TukiShapes.pill)
                            .clickable {
                                onSwitchMode(if (isRegister) AuthMode.LOGIN else AuthMode.REGISTER)
                            }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(switchRes),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.text,
                            textDecoration = TextDecoration.Underline,
                        )
                    }
                }

                Text(
                    text = noticeText,
                    modifier = Modifier
                        .heightIn(min = 18.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

// Título grande con franja de resaltador detrás de la última palabra (correo.html).
@Composable
private fun HighlightedTitle(
    prefix: String,
    highlighted: String,
    breakLine: Boolean,
    markerColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val fullText = remember(prefix, highlighted, breakLine) {
        buildAnnotatedString {
            append(prefix)
            if (breakLine) append('\n')
            append(highlighted)
        }
    }
    val highlightStart = remember(prefix, breakLine) { prefix.length + if (breakLine) 1 else 0 }
    val highlightEnd = highlightStart + highlighted.length

    Text(
        text = fullText,
        onTextLayout = { layoutResult = it },
        modifier = modifier.drawBehind {
            val result = layoutResult ?: return@drawBehind
            if (highlightStart >= highlightEnd || highlightEnd > fullText.length) return@drawBehind
            val startBox = result.getBoundingBox(highlightStart)
            val endBox = result.getBoundingBox(highlightEnd - 1)
            val pad = 2.dp.toPx()
            val top = startBox.top + startBox.height * 0.60f
            val bottom = startBox.top + startBox.height * 0.92f
            drawRect(
                color = markerColor,
                topLeft = Offset(startBox.left - pad, top),
                size = Size(
                    width = (endBox.right - startBox.left) + pad * 2,
                    height = bottom - top,
                ),
            )
        },
        fontSize = if (breakLine) 38.sp else 30.sp,
        lineHeight = if (breakLine) 41.sp else 33.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1).sp,
        color = colors.text,
    )
}

// Campo de línea simple: la línea se engrosa en drawBehind para no mover el contenido.
@Composable
private fun AuthUnderlineField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean,
    errorDescription: String?,
    focusRequester: FocusRequester,
    compact: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = TukiTheme.colors
    var focused by remember { mutableStateOf(false) }
    val lineColor = when {
        isError -> colors.expenseOnHighlight
        focused -> colors.income
        else -> colors.textSecondary
    }
    val lineThickness = if (isError || focused) 3.dp else 1.5.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(if (compact) 58.dp else 60.dp)
            .drawBehind {
                val strokePx = lineThickness.toPx()
                val y = size.height - strokePx / 2f
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokePx,
                )
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 6.dp),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = colors.text,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
                ),
                cursorBrush = SolidColor(colors.income),
                visualTransformation = if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { focused = it.isFocused }
                    .semantics {
                        if (errorDescription != null) {
                            error(errorDescription)
                        }
                    },
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                color = colors.textSecondary,
                                fontSize = 17.sp,
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
private fun FieldNote(
    text: String,
    isError: Boolean,
    compact: Boolean,
    isSuccess: Boolean = false,
) {
    val colors = TukiTheme.colors
    if (compact && text.isEmpty()) return
    Text(
        text = text,
        modifier = Modifier
            .padding(top = if (compact) 4.dp else 8.dp)
            .heightIn(min = if (compact) 0.dp else 18.dp),
        fontSize = 12.sp,
        fontWeight = if (isError || isSuccess) FontWeight.Medium else FontWeight.Normal,
        color = when {
            isError -> colors.expenseOnHighlight
            isSuccess -> colors.income
            else -> colors.textSecondary
        },
    )
}

// Medidor de 8 tramos: uno por cada carácter mínimo de contraseña.
@Composable
private fun PasswordStrengthMeter(filledCount: Int) {
    val colors = TukiTheme.colors
    val segmentShape = RoundedCornerShape(2.dp)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(AuthFormValidator.MIN_PASSWORD_LENGTH) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(
                        color = if (index < filledCount) colors.income else colors.track,
                        shape = segmentShape,
                    ),
            )
        }
    }
}

@Composable
private fun AuthErrorBanner(error: AuthBannerError, onRetry: () -> Unit, onGoToLogin: () -> Unit) {
    val colors = TukiTheme.colors
    val (iconRes, messageRes) = when (error) {
        AuthBannerError.INVALID_CREDENTIALS ->
            R.drawable.ic_alert_circle to R.string.auth_error_credentials

        AuthBannerError.NO_CONNECTION ->
            R.drawable.ic_wifi_off to R.string.auth_error_no_connection

        AuthBannerError.EMAIL_TAKEN ->
            R.drawable.ic_alert_circle to R.string.auth_error_email_taken
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Assertive },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = colors.expenseOnHighlight,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = stringResource(messageRes),
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
            color = colors.expenseOnHighlight,
        )
        if (error == AuthBannerError.NO_CONNECTION || error == AuthBannerError.EMAIL_TAKEN) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(TukiShapes.pill)
                    .clickable {
                        if (error == AuthBannerError.NO_CONNECTION) onRetry() else onGoToLogin()
                    }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                val actionRes = if (error == AuthBannerError.NO_CONNECTION) {
                    R.string.action_retry
                } else {
                    R.string.auth_submit_login
                }
                Text(
                    text = stringResource(actionRes),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.text,
                    textDecoration = TextDecoration.Underline,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EmailLoginLightPreview() {
    TukiTheme(darkTheme = false) {
        EmailAuthScreen(
            state = EmailAuthUiState(mode = AuthMode.LOGIN),
            onBack = {},
            onNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSwitchMode = {},
            onGoogleClick = {},
            onGithubClick = {},
            onRetryClick = {},
            onSubmit = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EmailLoginDarkPreview() {
    TukiTheme(darkTheme = true) {
        EmailAuthScreen(
            state = EmailAuthUiState(
                mode = AuthMode.LOGIN,
                email = "ana@tuki.test",
                bannerError = AuthBannerError.INVALID_CREDENTIALS,
            ),
            onBack = {},
            onNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSwitchMode = {},
            onGoogleClick = {},
            onGithubClick = {},
            onRetryClick = {},
            onSubmit = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EmailRegisterLightPreview() {
    TukiTheme(darkTheme = false) {
        EmailAuthScreen(
            state = EmailAuthUiState(
                mode = AuthMode.REGISTER,
                name = "Ana",
                email = "ana@tuki.test",
                password = "clave",
            ),
            onBack = {},
            onNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSwitchMode = {},
            onGoogleClick = {},
            onGithubClick = {},
            onRetryClick = {},
            onSubmit = {},
        )
    }
}
