package bo.tuki.app.feature.auth.ui

import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.auth.data.GitHubAuthResult
import bo.tuki.app.feature.auth.data.GitHubOAuthCallbackBus
import bo.tuki.app.feature.auth.data.GitHubOAuthClient
import bo.tuki.app.feature.auth.data.GitHubOAuthOrigin
import bo.tuki.app.feature.auth.data.GoogleIdTokenClient
import bo.tuki.app.feature.auth.domain.AuthError
import bo.tuki.app.feature.auth.domain.RegisterValidator
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

// Ruta de la pantalla de acceso con correo (Entrar y Crear cuenta).
@Serializable
data object LoginRoute

// Pantalla con dos modos: entrar y crear cuenta (docs/producto/wireframes/acceso.md).
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: LoginViewModel = koinViewModel(),
    googleIdTokenClient: GoogleIdTokenClient = koinInject(),
    gitHubOAuthClient: GitHubOAuthClient = koinInject(),
    gitHubCallbackBus: GitHubOAuthCallbackBus = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val pendingGitHubUri by gitHubCallbackBus.pendingCallbackUri.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pendingGitHubUri) {
        if (pendingGitHubUri != null &&
            gitHubOAuthClient.isPendingFor(GitHubOAuthOrigin.LOGIN)
        ) {
            val uri = gitHubCallbackBus.consume() ?: return@LaunchedEffect
            viewModel.onGitHubAuthResult(gitHubOAuthClient.parseCallback(uri))
        }
    }

    val startGoogleSignIn: () -> Unit = {
        viewModel.clearError()
        coroutineScope.launch {
            val result = googleIdTokenClient.requestIdToken(context)
            viewModel.onGoogleCredentialResult(result)
        }
    }

    val startGitHubSignIn: () -> Unit = {
        viewModel.clearError()
        val launched = gitHubOAuthClient.launchAuthorize(context, GitHubOAuthOrigin.LOGIN)
        if (!launched) {
            viewModel.onGitHubAuthResult(GitHubAuthResult.Unavailable)
        }
    }

    LoginScreenContent(
        uiState = uiState,
        onBack = onBack,
        onNameChanged = viewModel::onNameChanged,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onConfirmPasswordChanged = viewModel::onConfirmPasswordChanged,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onSwitchMode = viewModel::onSwitchMode,
        onContinueWithGoogle = startGoogleSignIn,
        onContinueWithGitHub = startGitHubSignIn,
        onSubmit = viewModel::submit,
        onRetry = viewModel::retry,
        onFocusHandled = viewModel::onFocusHandled,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LoginScreenContent(
    uiState: LoginUiState,
    onBack: () -> Unit,
    onNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSwitchMode: (AuthMode) -> Unit,
    onContinueWithGoogle: () -> Unit,
    onContinueWithGitHub: () -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    onFocusHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val focusManager = LocalFocusManager.current
    val nameFocusRequester = remember { FocusRequester() }
    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val confirmPasswordFocusRequester = remember { FocusRequester() }
    val isKeyboardOpen = WindowInsets.isImeVisible
    val scrollState = rememberScrollState()
    val isRegister = uiState.mode == AuthMode.REGISTER

    LaunchedEffect(uiState.focusTarget) {
        when (uiState.focusTarget) {
            LoginFocusTarget.NAME -> {
                nameFocusRequester.requestFocus()
                onFocusHandled()
            }

            LoginFocusTarget.EMAIL -> {
                emailFocusRequester.requestFocus()
                onFocusHandled()
            }

            LoginFocusTarget.PASSWORD -> {
                passwordFocusRequester.requestFocus()
                onFocusHandled()
            }

            LoginFocusTarget.CONFIRM_PASSWORD -> {
                confirmPasswordFocusRequester.requestFocus()
                onFocusHandled()
            }

            null -> Unit
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .clipToBounds(),
    ) {
        // Isotipo decorativo más compacto en registro para dejar lugar a los cuatro campos.
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(if (isRegister) 180.dp else 220.dp)
                .offset(x = 72.dp, y = if (isRegister) (-44).dp else (-36).dp)
                .graphicsLayer { rotationZ = -12f },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .offset(x = (-10).dp)
                    .size(48.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = stringResource(R.string.action_back),
                    modifier = Modifier.size(22.dp),
                    tint = colors.text,
                )
            }

            Spacer(modifier = Modifier.height(if (isRegister || isKeyboardOpen) 8.dp else 20.dp))

            LoginTitle(isRegister = isRegister, compact = isKeyboardOpen)

            if (!isRegister) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.login_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }

            Spacer(modifier = Modifier.height(if (isRegister || isKeyboardOpen) 12.dp else 22.dp))

            if (isRegister) {
                LoginUnderlineField(
                    label = stringResource(R.string.register_name_label),
                    value = uiState.name,
                    onValueChange = { value ->
                        if (value.length <= RegisterValidator.MAX_NAME_LENGTH) {
                            onNameChanged(value)
                        }
                    },
                    placeholder = stringResource(R.string.register_name_placeholder),
                    helperText = when (uiState.nameError) {
                        LoginNameError.EMPTY -> stringResource(R.string.login_error_name_empty)

                        LoginNameError.TOO_LONG -> stringResource(
                            R.string.login_error_name_too_long,
                        )

                        null -> null
                    },
                    isError = uiState.nameError != null,
                    enabled = !uiState.isLoading,
                    focusRequester = nameFocusRequester,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { emailFocusRequester.requestFocus() },
                    ),
                    trailingContent = {},
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            LoginUnderlineField(
                label = stringResource(R.string.login_email_label),
                value = uiState.email,
                onValueChange = onEmailChanged,
                placeholder = stringResource(R.string.login_email_placeholder),
                helperText = uiState.emailError?.let {
                    stringResource(R.string.login_error_email_invalid)
                },
                isError = uiState.emailError != null,
                enabled = !uiState.isLoading,
                focusRequester = emailFocusRequester,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { passwordFocusRequester.requestFocus() },
                ),
                trailingContent = {
                    if (uiState.isEmailValid) {
                        Icon(
                            painter = painterResource(R.drawable.ic_circle_check),
                            contentDescription = stringResource(R.string.login_email_valid),
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(22.dp),
                            tint = colors.income,
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(4.dp))

            val passwordHelper = if (isRegister) {
                registerPasswordHelperText(uiState.password, uiState.passwordError)
            } else {
                uiState.passwordError?.let { stringResource(R.string.login_error_password_empty) }
            }

            LoginUnderlineField(
                label = stringResource(R.string.login_password_label),
                value = uiState.password,
                onValueChange = onPasswordChanged,
                placeholder = "",
                helperText = passwordHelper,
                isError = uiState.passwordError != null,
                enabled = !uiState.isLoading,
                focusRequester = passwordFocusRequester,
                visualTransformation = if (uiState.passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (isRegister) ImeAction.Next else ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { confirmPasswordFocusRequester.requestFocus() },
                    onDone = {
                        focusManager.clearFocus()
                        onSubmit()
                    },
                ),
                trailingContent = {
                    IconButton(onClick = onTogglePasswordVisibility) {
                        Icon(
                            painter = painterResource(
                                if (uiState.passwordVisible) {
                                    R.drawable.ic_eye_off
                                } else {
                                    R.drawable.ic_eye
                                },
                            ),
                            contentDescription = stringResource(
                                if (uiState.passwordVisible) {
                                    R.string.login_password_hide
                                } else {
                                    R.string.login_password_show
                                },
                            ),
                            modifier = Modifier.size(22.dp),
                            tint = colors.textSecondary,
                        )
                    }
                },
                belowLineContent = if (isRegister) {
                    { PasswordStrengthMeter(length = uiState.password.length) }
                } else {
                    null
                },
            )

            if (isRegister) {
                Spacer(modifier = Modifier.height(4.dp))
                val confirmHelper = when {
                    uiState.confirmPasswordError == LoginConfirmPasswordError.EMPTY -> {
                        stringResource(R.string.login_error_confirm_empty)
                    }

                    uiState.confirmPasswordError == LoginConfirmPasswordError.MISMATCH -> {
                        stringResource(R.string.login_error_confirm_mismatch)
                    }

                    uiState.confirmPasswordMatches -> {
                        stringResource(R.string.register_password_match)
                    }

                    else -> null
                }
                LoginUnderlineField(
                    label = stringResource(R.string.register_confirm_password_label),
                    value = uiState.confirmPassword,
                    onValueChange = onConfirmPasswordChanged,
                    placeholder = "",
                    helperText = confirmHelper,
                    isError = uiState.confirmPasswordError != null,
                    isSuccess = uiState.confirmPasswordMatches,
                    enabled = !uiState.isLoading,
                    focusRequester = confirmPasswordFocusRequester,
                    visualTransformation = if (uiState.passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            onSubmit()
                        },
                    ),
                    trailingContent = {},
                )
            }

            uiState.error?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                LoginErrorBanner(
                    error = error,
                    onRetry = when (uiState.retryTarget) {
                        AuthRetryTarget.GOOGLE -> onContinueWithGoogle
                        AuthRetryTarget.GITHUB -> onContinueWithGitHub
                        AuthRetryTarget.FORM -> onRetry
                    },
                    onSwitchToLogin = { onSwitchMode(AuthMode.LOGIN) },
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LoginSubmitButton(
                label = stringResource(
                    if (isRegister) R.string.register_submit else R.string.login_submit,
                ),
                enabled = !uiState.isLoading,
                onClick = {
                    focusManager.clearFocus()
                    onSubmit()
                },
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(14.dp))

            if (!isRegister) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
                    Text(
                        text = stringResource(R.string.auth_or_continue_with),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SocialProviderButton(
                        iconRes = R.drawable.ic_brand_google,
                        label = stringResource(R.string.auth_provider_google),
                        enabled = !uiState.isLoading,
                        onClick = onContinueWithGoogle,
                        modifier = Modifier.weight(1f),
                    )
                    SocialProviderButton(
                        iconRes = R.drawable.ic_brand_github,
                        label = stringResource(R.string.auth_provider_github),
                        enabled = !uiState.isLoading,
                        onClick = onContinueWithGitHub,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        if (isRegister) R.string.auth_has_account else R.string.auth_no_account,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                TextButton(
                    onClick = {
                        onSwitchMode(if (isRegister) AuthMode.LOGIN else AuthMode.REGISTER)
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (isRegister) {
                                R.string.auth_sign_in_link
                            } else {
                                R.string.auth_create_account_link
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                        ),
                        color = colors.text,
                    )
                }
            }
        }

        if (uiState.isLoading) {
            LoginLoadingOverlay(
                isSlow = uiState.isSlowLoading,
                titleRes = if (isRegister) {
                    R.string.register_loading_title
                } else {
                    R.string.login_loading_title
                },
            )
        }
    }
}

@Composable
private fun registerPasswordHelperText(
    password: String,
    passwordError: LoginPasswordError?,
): String {
    val missing = RegisterValidator.missingPasswordChars(password)
    return when {
        passwordError != null -> stringResource(R.string.login_error_password_short)
        missing == 0 -> stringResource(R.string.register_password_ready)
        password.isEmpty() -> stringResource(R.string.register_password_min)
        missing == 1 -> stringResource(R.string.register_password_missing_one)
        else -> stringResource(R.string.register_password_missing_many, missing)
    }
}

@Composable
private fun PasswordStrengthMeter(length: Int) {
    val colors = TukiTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(RegisterValidator.MIN_PASSWORD_LENGTH) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (index < length) colors.income else colors.track),
            )
        }
    }
}

@Composable
private fun LoginTitle(isRegister: Boolean, compact: Boolean) {
    val colors = TukiTheme.colors
    // En claro el subrayado es lima; en oscuro usa segmentThumb para conservar contraste.
    val isDark = colors.background.luminance() < 0.5f
    val highlightColor = if (isDark) colors.segmentThumb else colors.lime
    val fontSize = when {
        isRegister -> 30.sp
        compact -> 30.sp
        else -> 38.sp
    }
    val lineHeight = if (isRegister || compact) 34.sp else 42.sp
    val titleStyle = MaterialTheme.typography.displayMedium.copy(
        fontSize = fontSize,
        lineHeight = lineHeight,
        letterSpacing = (-1).sp,
    )
    val prefixRes = if (isRegister) R.string.register_title_prefix else R.string.login_title_prefix
    val highlightRes = if (isRegister) {
        R.string.register_title_highlight
    } else {
        R.string.login_title_highlight
    }

    if (isRegister) {
        Row(
            modifier = Modifier.semantics { heading() },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = stringResource(prefixRes), style = titleStyle, color = colors.text)
            HighlightedTitleWord(
                text = stringResource(highlightRes),
                style = titleStyle,
                color = colors.text,
                highlightColor = highlightColor,
            )
        }
    } else {
        Column(modifier = Modifier.semantics { heading() }) {
            Text(text = stringResource(prefixRes), style = titleStyle, color = colors.text)
            HighlightedTitleWord(
                text = stringResource(highlightRes),
                style = titleStyle,
                color = colors.text,
                highlightColor = highlightColor,
            )
        }
    }
}

@Composable
private fun HighlightedTitleWord(
    text: String,
    style: TextStyle,
    color: androidx.compose.ui.graphics.Color,
    highlightColor: androidx.compose.ui.graphics.Color,
) {
    Text(
        text = text,
        style = style,
        color = color,
        modifier = Modifier.drawBehind {
            val top = size.height * 0.62f
            val bandHeight = size.height * 0.30f
            drawRect(
                color = highlightColor,
                topLeft = Offset(0f, top),
                size = Size(size.width, bandHeight),
            )
        },
    )
}

// Campo de línea simple: etiqueta arriba, línea de 1,5 dp en reposo y 3 dp con foco
// o error sin mover el contenido (docs/producto/wireframes/README.md).
@Composable
private fun LoginUnderlineField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    helperText: String?,
    isError: Boolean,
    enabled: Boolean,
    focusRequester: FocusRequester,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    trailingContent: @Composable () -> Unit,
    isSuccess: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    belowLineContent: (@Composable () -> Unit)? = null,
) {
    val colors = TukiTheme.colors
    var isFocused by remember { mutableStateOf(false) }
    val lineColor = when {
        isError -> colors.expenseOnHighlight
        isFocused -> colors.income
        else -> colors.textSecondary
    }
    val lineStroke = if (isError || isFocused) 3.dp else 1.5.dp
    val helperColor = when {
        isError -> colors.expenseOnHighlight
        isSuccess -> colors.income
        else -> colors.textSecondary
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .drawBehind {
                    val strokePx = lineStroke.toPx()
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, size.height - strokePx / 2f),
                        end = Offset(size.width, size.height - strokePx / 2f),
                        strokeWidth = strokePx,
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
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
                        visualTransformation = visualTransformation,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .onFocusChanged { focusState -> isFocused = focusState.isFocused },
                    )
                }
            }
            trailingContent()
        }
        belowLineContent?.invoke()
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = helperText.orEmpty(),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isError || isSuccess) FontWeight.Medium else FontWeight.Normal,
            ),
            color = helperColor,
            modifier = Modifier
                .defaultMinSize(minHeight = 16.dp)
                .semantics {
                    if (isError && helperText != null) {
                        liveRegion = LiveRegionMode.Polite
                    }
                },
        )
    }
}

@Composable
internal fun LoginErrorBanner(
    error: AuthError,
    onRetry: () -> Unit,
    onSwitchToLogin: (() -> Unit)? = null,
) {
    val colors = TukiTheme.colors
    val messageRes = when (error) {
        AuthError.InvalidCredentials -> R.string.login_error_invalid_credentials
        AuthError.EmailTaken -> R.string.login_error_email_taken
        AuthError.InvalidGoogleToken -> R.string.login_error_invalid_google_token
        AuthError.GoogleUnavailable -> R.string.login_error_google_unavailable
        AuthError.InvalidGitHubCode -> R.string.login_error_invalid_github_code
        AuthError.GitHubUnavailable -> R.string.login_error_github_unavailable
        AuthError.NetworkError -> R.string.login_error_network
        AuthError.ServiceUnavailable -> R.string.login_error_service_unavailable
        is AuthError.ValidationError, AuthError.UnknownError -> R.string.login_error_unknown
    }
    val isConnectivityError =
        error is AuthError.NetworkError || error is AuthError.ServiceUnavailable
    val iconRes = if (isConnectivityError) R.drawable.ic_wifi_off else R.drawable.ic_alert_circle

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = colors.expenseOnHighlight,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = colors.expenseOnHighlight,
            modifier = Modifier.weight(1f),
        )
        if (isConnectivityError) {
            TextButton(
                onClick = onRetry,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.action_retry),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                    ),
                    color = colors.text,
                )
            }
        } else if (error is AuthError.EmailTaken && onSwitchToLogin != null) {
            TextButton(
                onClick = onSwitchToLogin,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.auth_switch_to_login),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                    ),
                    color = colors.text,
                )
            }
        }
    }
}

@Composable
private fun SocialProviderButton(
    iconRes: Int,
    label: String,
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
            containerColor = colors.surface,
            contentColor = colors.text,
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp),
        modifier = modifier
            .height(52.dp)
            .border(0.5.dp, colors.border, TukiShapes.pill),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = colors.text,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}

@Composable
private fun LoginSubmitButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = TukiTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = TukiShapes.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.lime,
            contentColor = colors.textOnLime,
            disabledContainerColor = colors.lime.copy(alpha = 0.5f),
            disabledContentColor = colors.textOnLime.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(
            start = 24.dp,
            end = 8.dp,
            top = 8.dp,
            bottom = 8.dp,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
                    modifier = Modifier.size(21.dp),
                    tint = colors.lime,
                )
            }
        }
    }
}

// Indicador giratorio a pantalla completa alrededor del logo (wireframe estados.md).
// Con movimiento reducido se atenúa en lugar de girar.
@Composable
internal fun LoginLoadingOverlay(
    isSlow: Boolean,
    @StringRes titleRes: Int = R.string.login_loading_title,
) {
    val colors = TukiTheme.colors
    val context = LocalContext.current
    val animationsEnabled = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) != 0f
        }.getOrDefault(true)
    }

    val transition = rememberInfiniteTransition(label = "login_loading")
    val animatedRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "login_ring_rotation",
    )
    val animatedAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "login_ring_alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            Box(
                modifier = Modifier.size(128.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (animationsEnabled) {
                                rotationZ = animatedRotation
                            } else {
                                alpha = animatedAlpha
                            }
                        },
                ) {
                    val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = colors.track,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                    drawArc(
                        color = colors.income,
                        startAngle = -90f,
                        sweepAngle = 90f,
                        useCenter = false,
                        style = stroke,
                    )
                }
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                color = colors.text,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    if (isSlow) R.string.login_loading_slow_hint else R.string.login_loading_hint,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
