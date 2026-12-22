package bo.tuki.app.feature.more.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.offline.SyncLight
import bo.tuki.app.core.offline.SyncUiState
import bo.tuki.app.core.offline.syncLightColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Tarjeta de control manual de sincronización en la pestaña Más.
@Composable
internal fun MoreSyncCard(
    state: SyncUiState,
    onSyncNow: () -> Unit,
    onReLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val dotColor = syncLightColor(state.light)
    val title = when (state.light) {
        SyncLight.ONLINE -> stringResource(R.string.sync_status_online)

        SyncLight.OFFLINE -> stringResource(R.string.sync_status_offline)

        SyncLight.PENDING -> pluralStringResource(
            R.plurals.sync_pending_count,
            state.pendingCount,
            state.pendingCount,
        )

        SyncLight.SYNCING -> stringResource(R.string.sync_status_syncing)

        SyncLight.SESSION_EXPIRED -> stringResource(R.string.sync_status_expired)

        SyncLight.ERROR -> if (state.lastError == null) {
            pluralStringResource(
                R.plurals.sync_rejected_count,
                state.rejectedCount,
                state.rejectedCount,
            )
        } else {
            stringResource(R.string.sync_status_error)
        }
    }

    val lastSyncText = state.lastSyncedAtMillis?.let { millis ->
        val formatted = Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))
        stringResource(R.string.sync_last_time, formatted)
    } ?: stringResource(R.string.sync_never)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = colors.surface, shape = RoundedCornerShape(22.dp))
            .border(width = 0.5.dp, color = colors.border, shape = RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color = dotColor, shape = CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.sync_card_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.text,
                )
            }
            Icon(
                painter = painterResource(
                    if (state.isOnline) R.drawable.ic_wifi else R.drawable.ic_wifi_off,
                ),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = dotColor,
            )
        }

        val subtitle = when {
            state.sessionExpired -> stringResource(R.string.sync_expired_hint)

            !state.lastError.isNullOrBlank() -> state.lastError

            state.pendingCount > 0 && !state.isOnline -> pluralStringResource(
                R.plurals.sync_pending_count,
                state.pendingCount,
                state.pendingCount,
            ) + " · " + lastSyncText

            else -> lastSyncText
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )

        val buttonLabel = when {
            state.sessionExpired -> stringResource(R.string.sync_action_relogin)

            state.isSyncing -> stringResource(R.string.sync_status_syncing)

            !state.isOnline -> stringResource(R.string.sync_action_offline)

            state.lastError != null -> stringResource(R.string.sync_action_retry)

            state.pendingCount > 0 -> stringResource(
                R.string.sync_action_now_count,
                state.pendingCount,
            )

            else -> stringResource(R.string.sync_action_refresh)
        }
        val buttonEnabled = state.sessionExpired || state.canSyncNow
        val onButtonClick = if (state.sessionExpired) onReLogin else onSyncNow

        Button(
            onClick = onButtonClick,
            enabled = buttonEnabled,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.sessionExpired) {
                    colors.expenseLarge
                } else {
                    colors.lime
                },
                contentColor = if (state.sessionExpired) {
                    colors.surface
                } else {
                    colors.textOnLime
                },
            ),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            if (state.isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Icon(
                    painter = painterResource(
                        if (state.sessionExpired) R.drawable.ic_logout else R.drawable.ic_refresh,
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = buttonLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}
