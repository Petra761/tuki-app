package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.domain.AccountsError

// Bloques con la forma del contenido mientras llegan la lista y el balance.
@Composable
internal fun AccountsSkeleton(modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(TukiShapes.highlightCard)
                .background(colors.track),
        )
        Spacer(modifier = Modifier.height(16.dp))
        SkeletonSection()
        SkeletonSection()
        SkeletonSection()
        SkeletonSection()
    }
}

@Composable
private fun SkeletonSection() {
    val colors = TukiTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(TukiShapes.tile)
            .background(colors.track),
    )
    Spacer(modifier = Modifier.height(10.dp))
    Row {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(100.dp)
                .clip(TukiShapes.tile)
                .background(colors.track),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(100.dp)
                .clip(TukiShapes.tile)
                .background(colors.track),
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
internal fun AccountsEmptyState(onCreate: () -> Unit, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_wallet),
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = colors.textSecondary,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.accounts_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = colors.text,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.accounts_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        PrimaryAccountButton(
            text = stringResource(R.string.accounts_create_first),
            onClick = onCreate,
        )
    }
}

@Composable
internal fun AccountsErrorState(
    error: AccountsError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val (titleRes, messageRes) = when (error) {
        is AccountsError.Network -> R.string.accounts_error_title to R.string.accounts_error_message

        is AccountsError.ServiceUnavailable -> {
            R.string.accounts_error_title to R.string.accounts_error_service_message
        }

        else -> R.string.accounts_error_generic_title to R.string.accounts_error_generic_message
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_wifi_off),
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = colors.textSecondary,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleMedium,
            color = colors.text,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        PrimaryAccountButton(text = stringResource(R.string.action_retry), onClick = onRetry)
    }
}

@Composable
private fun PrimaryAccountButton(text: String, onClick: () -> Unit) {
    val colors = TukiTheme.colors
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = TukiShapes.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.lime,
            contentColor = colors.textOnLime,
        ),
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}
