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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.BottomBarFollowsScroll
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTabHeader
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.designsystem.bottomBarHeight
import bo.tuki.app.core.offline.RejectedChange
import bo.tuki.app.core.offline.RejectedChanges
import bo.tuki.app.core.offline.SyncCoordinator
import bo.tuki.app.core.offline.SyncStatusPill
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

// Ruta de la pestaña Más en la navegación.
@Serializable
data object MoreRoute

@Composable
fun MoreScreen(
    modifier: Modifier = Modifier,
    viewModel: MoreViewModel = koinViewModel(),
    syncCoordinator: SyncCoordinator = koinInject(),
    onCategories: () -> Unit = {},
    onProfile: () -> Unit = {},
    onReLogin: () -> Unit = {},
    rejectedChanges: RejectedChanges = koinInject(),
    onFixMovement: (RejectedChange) -> Unit = {},
) {
    val colors = TukiTheme.colors
    val profileState by viewModel.profileState.collectAsState()
    val syncState by syncCoordinator.uiState.collectAsState()
    val rejected by remember(rejectedChanges) { rejectedChanges.observe() }
        .collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var selectedComingSoonLabelRes by rememberSaveable { mutableStateOf<Int?>(null) }

    val scroll = rememberScrollState()
    BottomBarFollowsScroll { scroll.canScrollForward }

    Column(modifier = modifier.fillMaxSize()) {
        TukiTabHeader(
            title = stringResource(R.string.title_more),
            trailing = { SyncStatusPill(onClick = {}) },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp)
                .padding(bottom = bottomBarHeight),
        ) {
            MoreProfileCard(
                state = profileState,
                onClick = onProfile,
                onRetry = viewModel::retryProfile,
            )

            Spacer(modifier = Modifier.height(12.dp))

            MoreSyncCard(
                state = syncState,
                onSyncNow = {
                    scope.launch {
                        syncCoordinator.syncNow()
                        viewModel.retryProfile()
                    }
                },
                onReLogin = onReLogin,
            )

            if (rejected.isNotEmpty()) {
                MoreRejectedCard(
                    changes = rejected,
                    onFixMovement = onFixMovement,
                    onRename = { change, name -> rejectedChanges.rename(change.id, name) },
                    onDiscard = { scope.launch { rejectedChanges.discard(it.id) } },
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            MoreSectionTitle(title = stringResource(R.string.more_section_options))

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

            Spacer(modifier = Modifier.height(16.dp))

            MoreSectionTitle(title = stringResource(R.string.more_section_coming_soon))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                COMING_SOON_ROWS.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { option ->
                            val label = stringResource(option.labelRes)
                            MoreOptionTile(
                                iconRes = option.iconRes,
                                label = label,
                                comingSoon = true,
                                onClick = { selectedComingSoonLabelRes = option.labelRes },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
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

            val noticeText = selectedComingSoonLabelRes?.let { labelRes ->
                stringResource(R.string.more_coming_soon_notice, stringResource(labelRes))
            }.orEmpty()
            Text(
                text = noticeText,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 20.dp)
                    .padding(bottom = 16.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            pendingChanges = syncState.pendingCount + syncState.rejectedCount,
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

private data class ComingSoonOption(val iconRes: Int, val labelRes: Int)

private val COMING_SOON_ROWS = listOf(
    listOf(
        ComingSoonOption(R.drawable.ic_chart_pie, R.string.more_option_budgets),
        ComingSoonOption(R.drawable.ic_bolt, R.string.more_option_shortcuts),
        ComingSoonOption(R.drawable.ic_tag, R.string.more_option_tags),
    ),
    listOf(
        ComingSoonOption(R.drawable.ic_stack_2, R.string.more_option_account_types),
        ComingSoonOption(R.drawable.ic_shield_check, R.string.more_option_security),
        ComingSoonOption(R.drawable.ic_help_circle, R.string.more_option_help),
    ),
)

@Composable
private fun MoreSectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier
            .padding(bottom = 8.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        color = TukiTheme.colors.text,
    )
}

@Composable
private fun MoreOptionTile(
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    comingSoon: Boolean = false,
) {
    val colors = TukiTheme.colors
    val tileShape = RoundedCornerShape(22.dp)
    val contentColor = if (comingSoon) colors.textSecondary else colors.text
    val accessibilityLabel = if (comingSoon) {
        stringResource(R.string.more_coming_soon_cd, label)
    } else {
        label
    }

    val tileModifier = if (comingSoon) {
        val dashColor = colors.textSecondary
        Modifier
            .size(60.dp)
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val dash = 4.dp.toPx()
                val corner = 22.dp.toPx()
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f),
                    ),
                )
            }
    } else {
        Modifier
            .size(60.dp)
            .background(color = colors.surface, shape = tileShape)
            .border(width = 0.5.dp, color = colors.border, shape = tileShape)
    }

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 88.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = accessibilityLabel }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = tileModifier,
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = contentColor,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                lineHeight = 15.sp,
            ),
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
