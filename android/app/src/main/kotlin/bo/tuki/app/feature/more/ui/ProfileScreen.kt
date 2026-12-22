package bo.tuki.app.feature.more.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bo.tuki.app.BuildConfig
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.more.domain.ProfileError
import bo.tuki.app.feature.more.domain.UserProfile
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

// Ruta de la pantalla secundaria Perfil y ajustes (TK-85).
@Serializable
data object ProfileRoute

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        ProfileHeader(onBack = onBack)

        when (val current = state) {
            is ProfileUiState.Loading -> ProfileLoadingContent(
                isSlow = current.isSlow,
                modifier = Modifier.weight(1f),
            )

            is ProfileUiState.Error -> ProfileErrorContent(
                error = current.error,
                onRetry = viewModel::retry,
                modifier = Modifier.weight(1f),
            )

            is ProfileUiState.Success -> ProfileSuccessContent(
                profile = current.profile,
                onLogoutClick = { showLogoutDialog = true },
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            },
        )
    }
}

@Composable
private fun ProfileHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = stringResource(R.string.action_back),
                tint = TukiTheme.colors.text,
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.profile_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = TukiTheme.colors.text,
        )
    }
}

@Composable
private fun ProfileLoadingContent(isSlow: Boolean, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    val pulseAlpha = rememberSkeletonPulseAlpha()
    val loadingLabel = stringResource(R.string.profile_loading)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics {
                contentDescription = loadingLabel
                liveRegion = LiveRegionMode.Polite
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(72.dp)
                .graphicsLayer { alpha = pulseAlpha.value }
                .background(color = colors.track, shape = TukiShapes.circle),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(width = 140.dp, height = 14.dp)
                .graphicsLayer { alpha = pulseAlpha.value }
                .background(color = colors.track, shape = RoundedCornerShape(7.dp)),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(width = 180.dp, height = 12.dp)
                .graphicsLayer { alpha = pulseAlpha.value }
                .background(color = colors.track, shape = RoundedCornerShape(6.dp)),
        )
        Spacer(modifier = Modifier.height(22.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .graphicsLayer { alpha = pulseAlpha.value }
                .background(color = colors.track, shape = TukiShapes.highlightCard),
        )
        Spacer(modifier = Modifier.height(14.dp))
        repeat(3) { index ->
            if (index > 0) {
                HorizontalDivider(thickness = 0.5.dp, color = colors.border)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 120.dp, height = 12.dp)
                        .graphicsLayer { alpha = pulseAlpha.value }
                        .background(color = colors.track, shape = RoundedCornerShape(6.dp)),
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 12.dp)
                        .graphicsLayer { alpha = pulseAlpha.value }
                        .background(color = colors.track, shape = RoundedCornerShape(6.dp)),
                )
            }
        }
        if (isSlow) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.profile_loading_slow),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ProfileErrorContent(
    error: ProfileError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val messageRes = when (error) {
        ProfileError.NetworkError -> R.string.profile_error_network
        ProfileError.ServiceUnavailable -> R.string.profile_error_service
        ProfileError.Unauthorized, ProfileError.UnknownError -> R.string.profile_error_unknown
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 34.dp, bottom = 24.dp, start = 12.dp, end = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Assertive },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_wifi_off),
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = colors.textSecondary,
            )
            Text(
                text = stringResource(R.string.profile_error_title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
        Button(
            onClick = onRetry,
            shape = TukiShapes.pill,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.lime,
                contentColor = colors.textOnLime,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_refresh),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_retry),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun ProfileSuccessContent(
    profile: UserProfile,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val displayName = profile.displayName.ifBlank {
        stringResource(R.string.profile_fallback_name)
    }
    val planLabel = if (profile.plan.equals("free", ignoreCase = true)) {
        stringResource(R.string.profile_plan_free)
    } else {
        profile.plan.replaceFirstChar { it.uppercase() }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(color = colors.lime, shape = TukiShapes.circle),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = profile.avatarInitial,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textOnLime,
                    )
                }
                Text(
                    text = displayName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.text,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = profile.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = colors.highlight, shape = TukiShapes.highlightCard)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_package),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = colors.textOnHighlight,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.profile_plan_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.secondaryOnHighlight,
                    )
                    Text(
                        text = planLabel,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textOnHighlight,
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                ProfileInfoRow(
                    iconRes = R.drawable.ic_moon,
                    label = stringResource(R.string.profile_theme_label),
                    value = stringResource(R.string.profile_theme_system),
                    showDivider = false,
                )
                ProfileInfoRow(
                    iconRes = R.drawable.ic_coin,
                    label = stringResource(R.string.profile_currency_label),
                    value = stringResource(R.string.profile_currency_bob),
                    showDivider = true,
                )
                ProfileInfoRow(
                    iconRes = R.drawable.ic_info_circle,
                    label = stringResource(R.string.profile_version_label),
                    value = BuildConfig.VERSION_NAME,
                    showDivider = true,
                )
            }
        }

        TextButton(
            onClick = onLogoutClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_logout),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.expenseOnHighlight,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_logout),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.expenseOnHighlight,
            )
        }
    }
}

@Composable
private fun ProfileInfoRow(iconRes: Int, label: String, value: String, showDivider: Boolean) {
    val colors = TukiTheme.colors
    if (showDivider) {
        HorizontalDivider(thickness = 0.5.dp, color = colors.border)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = colors.text,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.text,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.End,
        )
    }
}

// Reutilizado en Más y en Perfil y ajustes para pedir confirmación antes de cerrar sesión.
@Composable
internal fun LogoutConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    pendingChanges: Int = 0,
) {
    val colors = TukiTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = TukiShapes.dialog,
        containerColor = colors.background,
        title = {
            Text(
                text = stringResource(R.string.logout_dialog_title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
            )
        },
        text = {
            Text(
                text = if (pendingChanges > 0) {
                    stringResource(R.string.sync_logout_pending_warning, pendingChanges)
                } else {
                    stringResource(R.string.logout_dialog_message)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = colors.text,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = TukiShapes.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.lime,
                    contentColor = colors.textOnLime,
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.action_logout),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    )
}

@Composable
internal fun rememberSkeletonPulseAlpha(): State<Float> {
    val transition = rememberInfiniteTransition(label = "profile_skeleton")
    return transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeleton_alpha",
    )
}
