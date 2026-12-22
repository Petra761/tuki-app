package bo.tuki.app.feature.auth.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

// Ruta de la pantalla de bienvenida (primer destino sin sesión).
@Serializable
data object WelcomeRoute

// Bienvenida con abanico de tarjetas, Google, GitHub y acceso con correo (wireframe acceso.md).
@Composable
fun WelcomeScreen(
    onContinueWithEmail: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WelcomeViewModel = koinViewModel(),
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
            gitHubOAuthClient.isPendingFor(GitHubOAuthOrigin.WELCOME)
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
        val launched = gitHubOAuthClient.launchAuthorize(context, GitHubOAuthOrigin.WELCOME)
        if (!launched) {
            viewModel.onGitHubAuthResult(GitHubAuthResult.Unavailable)
        }
    }

    WelcomeScreenContent(
        uiState = uiState,
        onContinueWithGoogle = startGoogleSignIn,
        onContinueWithGitHub = startGitHubSignIn,
        onContinueWithEmail = onContinueWithEmail,
        modifier = modifier,
    )
}

@Composable
internal fun WelcomeScreenContent(
    uiState: WelcomeUiState,
    onContinueWithGoogle: () -> Unit,
    onContinueWithGitHub: () -> Unit,
    onContinueWithEmail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.text,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            WelcomeCardFan()

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.welcome_title),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 30.sp,
                    lineHeight = 35.sp,
                    letterSpacing = (-0.4).sp,
                ),
                color = colors.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.welcome_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )

            Spacer(modifier = Modifier.weight(1f))

            uiState.error?.let { error ->
                Spacer(modifier = Modifier.height(14.dp))
                LoginErrorBanner(
                    error = error,
                    onRetry = if (uiState.retryTarget == WelcomeRetryTarget.GITHUB) {
                        onContinueWithGitHub
                    } else {
                        onContinueWithGoogle
                    },
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onContinueWithGoogle,
                enabled = !uiState.isLoading,
                shape = TukiShapes.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.lime,
                    contentColor = colors.textOnLime,
                    disabledContainerColor = colors.lime.copy(alpha = 0.5f),
                    disabledContentColor = colors.textOnLime.copy(alpha = 0.5f),
                ),
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_brand_google),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.welcome_continue_google),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onContinueWithGitHub,
                enabled = !uiState.isLoading,
                shape = TukiShapes.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.surface,
                    contentColor = colors.text,
                    disabledContainerColor = colors.surface.copy(alpha = 0.5f),
                    disabledContentColor = colors.text.copy(alpha = 0.5f),
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .border(0.5.dp, colors.border, TukiShapes.pill),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_brand_github),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.welcome_continue_github),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onContinueWithEmail,
                enabled = !uiState.isLoading,
                shape = TukiShapes.pill,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mail),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = colors.text,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.welcome_continue_email),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.text,
                )
            }
        }

        if (uiState.isLoading) {
            LoginLoadingOverlay(
                isSlow = uiState.isSlowLoading,
                titleRes = R.string.login_loading_title,
            )
        }
    }
}

@Composable
private fun WelcomeCardFan() {
    val colors = TukiTheme.colors
    val isDark = colors.background.luminance() < 0.5f
    val circleColor = colors.highlight
    val stitchColor = if (isDark) colors.textSecondary else colors.track
    val walletFrameColor = if (isDark) colors.segmentThumb else colors.track

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp),
        contentAlignment = Alignment.Center,
    ) {
        val circleSize = minOf(maxWidth - 40.dp, 220.dp)
        Box(
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .background(circleColor),
        )

        // Efectivo (billetera con costuras).
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 4.dp, y = 40.dp)
                .graphicsLayer { rotationZ = -9f }
                .size(width = 142.dp, height = 100.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 10.dp,
                        topEnd = 22.dp,
                        bottomEnd = 22.dp,
                        bottomStart = 10.dp,
                    ),
                )
                .background(colors.highlight)
                .border(
                    width = 0.5.dp,
                    color = colors.border,
                    shape = RoundedCornerShape(
                        topStart = 10.dp,
                        topEnd = 22.dp,
                        bottomEnd = 22.dp,
                        bottomStart = 10.dp,
                    ),
                )
                .drawBehind {
                    drawRoundRect(
                        color = stitchColor,
                        topLeft = Offset(5.dp.toPx(), 5.dp.toPx()),
                        size = Size(size.width - 10.dp.toPx(), size.height - 10.dp.toPx()),
                        cornerRadius = CornerRadius(14.dp.toPx()),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                        ),
                    )
                }
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.welcome_card_cash),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = colors.textOnHighlight,
                )
                Text(
                    text = stringResource(R.string.welcome_card_cash_amount),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.textOnHighlight,
                )
            }
        }

        // Billetera digital (marco de celular con ícono QR).
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-4).dp, y = 22.dp)
                .graphicsLayer { rotationZ = 8f }
                .size(width = 142.dp, height = 100.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.surface)
                .border(
                    width = 3.dp,
                    color = walletFrameColor,
                    shape = RoundedCornerShape(22.dp),
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_qrcode),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp),
                tint = colors.textSecondary,
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.welcome_card_wallet),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = colors.text,
                )
                Text(
                    text = stringResource(R.string.welcome_card_wallet_amount),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.text,
                )
            }
        }

        // Tarjeta bancaria (chip lima y señal sin contacto).
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-24).dp)
                .graphicsLayer { rotationZ = -1f }
                .size(width = 142.dp, height = 100.dp)
                .clip(TukiShapes.tile)
                .background(colors.segmentTrack)
                .border(0.5.dp, colors.border, TukiShapes.tile)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_wifi),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .graphicsLayer { rotationZ = 90f },
                tint = colors.textSecondary,
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(colors.lime),
                )
                Text(
                    text = stringResource(R.string.welcome_card_debit),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = colors.text,
                )
                Text(
                    text = stringResource(R.string.welcome_card_debit_amount),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.text,
                )
            }
        }
    }
}
