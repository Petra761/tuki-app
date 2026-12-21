package bo.tuki.app.feature.more.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTabHeader
import bo.tuki.app.core.designsystem.TukiTheme
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

// Ruta de la pestaña Más en la navegación.
@Serializable
data object MoreRoute

@Composable
fun MoreScreen(
    modifier: Modifier = Modifier,
    viewModel: MoreViewModel = koinViewModel(),
    onCategories: () -> Unit = {},
    onProfile: () -> Unit = {},
) {
    val colors = TukiTheme.colors
    val profileState by viewModel.profileState.collectAsState()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        TukiTabHeader(title = stringResource(R.string.title_more))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            MoreProfileCard(
                state = profileState,
                onClick = onProfile,
                onRetry = viewModel::retryProfile,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.more_section_options),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.text,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MoreOptionTile(
                    iconRes = R.drawable.ic_category,
                    label = stringResource(R.string.more_option_categories),
                    onClick = onCategories,
                    modifier = Modifier.weight(1f),
                )
                MoreOptionTile(
                    iconRes = R.drawable.ic_settings,
                    label = stringResource(R.string.more_option_settings),
                    onClick = onProfile,
                    modifier = Modifier.weight(1f),
                )
                // Mantiene el ancho de cuadrícula de 3 columnas del prototipo.
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        TextButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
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
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.expenseOnHighlight,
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
private fun MoreProfileCard(state: ProfileUiState, onClick: () -> Unit, onRetry: () -> Unit) {
    val colors = TukiTheme.colors
    val cardLabel = when (state) {
        is ProfileUiState.Success -> {
            val name = state.profile.displayName.ifBlank {
                stringResource(R.string.profile_fallback_name)
            }
            stringResource(R.string.more_profile_cd, name)
        }

        is ProfileUiState.Loading -> stringResource(R.string.profile_loading)

        is ProfileUiState.Error -> stringResource(R.string.profile_title)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 80.dp)
            .clip(TukiShapes.highlightCard)
            .background(color = colors.highlight)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = cardLabel }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (state) {
            is ProfileUiState.Loading -> {
                val pulseAlpha = rememberSkeletonPulseAlpha()
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer { alpha = pulseAlpha.value }
                        .background(color = colors.track, shape = TukiShapes.circle),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 120.dp, height = 14.dp)
                            .graphicsLayer { alpha = pulseAlpha.value }
                            .background(color = colors.track, shape = RoundedCornerShape(7.dp)),
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 170.dp, height = 12.dp)
                            .graphicsLayer { alpha = pulseAlpha.value }
                            .background(color = colors.track, shape = RoundedCornerShape(6.dp)),
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = colors.textOnHighlight,
                )
            }

            is ProfileUiState.Error -> {
                Icon(
                    painter = painterResource(R.drawable.ic_wifi_off),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = colors.secondaryOnHighlight,
                )
                Text(
                    text = stringResource(R.string.more_profile_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryOnHighlight,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onRetry,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_refresh),
                        contentDescription = stringResource(R.string.action_retry),
                        tint = colors.textOnHighlight,
                    )
                }
            }

            is ProfileUiState.Success -> {
                val displayName = state.profile.displayName.ifBlank {
                    stringResource(R.string.profile_fallback_name)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(color = colors.lime, shape = TukiShapes.circle),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = state.profile.avatarInitial,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textOnLime,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textOnHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = state.profile.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.secondaryOnHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = colors.textOnHighlight,
                )
            }
        }
    }
}

@Composable
private fun MoreOptionTile(
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val tileShape = RoundedCornerShape(22.dp)

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 88.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(color = colors.surface, shape = tileShape)
                .border(width = 0.5.dp, color = colors.border, shape = tileShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = colors.text,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                lineHeight = 15.sp,
            ),
            color = colors.text,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
