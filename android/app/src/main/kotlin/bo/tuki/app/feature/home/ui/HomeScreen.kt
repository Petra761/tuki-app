package bo.tuki.app.feature.home.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.offline.SyncStatusPill
import bo.tuki.app.feature.categories.ui.IconTile
import bo.tuki.app.feature.home.domain.Dashboard
import bo.tuki.app.feature.home.domain.RecentMovement
import bo.tuki.app.feature.home.domain.money
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable
data object HomeRoute

@Composable
fun HomeScreen(
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenMovement: (String) -> Unit = {},
    onOpenSync: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp).padding(top = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        val current = state
        Header((current as? HomeState.Ready)?.dashboard?.name, onOpenSync)
        when (current) {
            HomeState.Loading -> LoadingBlocks()

            is HomeState.Failed -> {
                val message = if (current.offline) R.string.home_offline else R.string.home_error
                Text(stringResource(message))
                Button(onClick = viewModel::refresh) {
                    Text(stringResource(R.string.action_retry))
                }
            }

            is HomeState.Ready -> {
                BalanceCard(current.dashboard)
                Distribution(current.dashboard)
                Recent(current.dashboard.recent, onSeeAll, onOpenMovement)
            }
        }
    }
}

@Composable
private fun Header(name: String?, onOpenSync: () -> Unit) {
    val colors = TukiTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            val greeting = if (name == null) {
                stringResource(R.string.home_hello)
            } else {
                stringResource(R.string.home_greeting, name)
            }
            Text(greeting, color = colors.textSecondary)
            Text(
                stringResource(R.string.title_home),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        SyncStatusPill(onClick = onOpenSync)
        Box(Modifier.size(44.dp).background(colors.lime, CircleShape), Alignment.Center) {
            Text(name?.take(1)?.uppercase() ?: "T", color = colors.textOnLime)
        }
    }
}

@Composable
private fun LoadingBlocks() {
    var slow by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(8000)
        slow = true
    }
    val pulse by rememberInfiniteTransition(label = "home").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "pulse",
    )
    Text(stringResource(if (slow) R.string.home_slow else R.string.home_loading))
    listOf(160, 48, 140, 56, 56).forEach {
        Spacer(
            Modifier.fillMaxWidth().height(it.dp)
                .background(
                    TukiTheme.colors.track.copy(alpha = pulse),
                    RoundedCornerShape(20.dp),
                ),
        )
    }
}

@Composable
private fun BalanceCard(data: Dashboard) {
    val colors = TukiTheme.colors
    Column(
        Modifier.fillMaxWidth().background(colors.highlight, RoundedCornerShape(28.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.home_balance), color = colors.secondaryOnHighlight)
        Text(
            money(data.balance),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textOnHighlight,
            fontWeight = FontWeight.Bold,
        )
        Text(
            stringResource(R.string.home_net, money(data.net)),
            color = if (data.net < 0) colors.expenseOnHighlight else colors.income,
        )
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(top = 8.dp)) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.home_income), color = colors.secondaryOnHighlight)
                Text(money(data.income), color = colors.textOnHighlight)
            }
            VerticalDivider(Modifier.fillMaxHeight(), color = colors.secondaryOnHighlight)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(stringResource(R.string.home_expenses), color = colors.secondaryOnHighlight)
                Text(money(data.expense), color = colors.textOnHighlight)
            }
        }
    }
}

@Composable
private fun Recent(
    items: List<RecentMovement>,
    onSeeAll: () -> Unit,
    onOpenMovement: (String) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.home_recent),
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
        )
        TextButton(onClick = onSeeAll) { Text(stringResource(R.string.home_all)) }
    }
    if (items.isEmpty()) {
        Icon(painterResource(R.drawable.ic_list), null)
        Text(stringResource(R.string.home_empty), fontWeight = FontWeight.SemiBold)
        Text(stringResource(R.string.home_hint), color = TukiTheme.colors.textSecondary)
    }
    items.forEach { item -> MovementRow(item, onClick = { onOpenMovement(item.id) }) }
}

@Composable
private fun MovementRow(item: RecentMovement, onClick: () -> Unit) {
    val colors = TukiTheme.colors
    val tint = when {
        item.credit -> colors.income
        item.smallDebit -> colors.expenseSmall
        else -> colors.expenseLarge
    }
    val today = LocalDate.now()
    val date = when (item.date) {
        today -> stringResource(R.string.home_today)
        today.minusDays(1) -> stringResource(R.string.home_yesterday)
        else -> item.date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(
                onClickLabel = stringResource(R.string.movement_open),
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(item.icon)
        Column(Modifier.weight(1f)) {
            Text(
                item.note?.takeIf { it.isNotBlank() } ?: item.category,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "${item.category} · $date",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        Text(
            money(item.cents, item.credit),
            color = tint,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (item.smallDebit) FontWeight.Normal else FontWeight.SemiBold,
        )
    }
}
