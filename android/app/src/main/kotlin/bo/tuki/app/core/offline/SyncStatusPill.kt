package bo.tuki.app.core.offline

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiSyncPill
import bo.tuki.app.core.designsystem.TukiTheme
import org.koin.compose.koinInject

// Color semántico de la luz según el estado de sincronización (usa roles de DESIGN.md).
@Composable
fun syncLightColor(light: SyncLight): Color {
    val colors = TukiTheme.colors
    return when (light) {
        SyncLight.ONLINE -> colors.income
        SyncLight.OFFLINE -> colors.textSecondary
        SyncLight.PENDING, SyncLight.SYNCING -> colors.expenseSmall
        SyncLight.SESSION_EXPIRED, SyncLight.ERROR -> colors.expenseLarge
    }
}

@Composable
fun SyncStatusPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
    syncCoordinator: SyncCoordinator = koinInject(),
) {
    val state by syncCoordinator.uiState.collectAsState()
    val label = when (state.light) {
        SyncLight.ONLINE -> stringResource(R.string.sync_badge_online)

        SyncLight.OFFLINE -> if (state.pendingCount > 0) {
            stringResource(R.string.sync_badge_pending, state.pendingCount)
        } else {
            stringResource(R.string.sync_badge_offline)
        }

        SyncLight.PENDING -> stringResource(R.string.sync_badge_pending, state.pendingCount)

        SyncLight.SYNCING -> stringResource(R.string.sync_badge_syncing)

        SyncLight.SESSION_EXPIRED -> stringResource(R.string.sync_badge_expired)

        SyncLight.ERROR -> if (state.rejectedCount > 0) {
            stringResource(R.string.sync_badge_review)
        } else {
            stringResource(R.string.sync_badge_error)
        }
    }
    TukiSyncPill(
        label = label.takeIf { showLabel },
        dotColor = syncLightColor(state.light),
        contentDescriptionText = stringResource(R.string.sync_badge_cd, label),
        onClick = onClick,
        modifier = modifier,
    )
}
