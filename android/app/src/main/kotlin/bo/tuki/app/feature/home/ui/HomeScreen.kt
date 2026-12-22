package bo.tuki.app.feature.home.ui

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.BottomBarFollowsScroll
import bo.tuki.app.core.designsystem.TUKI_ANIMATION_MILLIS
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.designsystem.animatedCents
import bo.tuki.app.core.designsystem.bottomBarHeight
import bo.tuki.app.core.offline.SyncStatusPill
import bo.tuki.app.feature.accounts.ui.AutoFitAmount
import bo.tuki.app.feature.categories.ui.IconTile
import bo.tuki.app.feature.home.domain.Dashboard
import bo.tuki.app.feature.home.domain.RecentMovement
import bo.tuki.app.feature.movements.ui.dayLabel
import bo.tuki.app.feature.movements.ui.isSmallExpense
import bo.tuki.app.feature.movements.ui.moneyText
import bo.tuki.app.feature.movements.ui.movementTint
import java.time.LocalDate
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
    val scroll = rememberScrollState()
    BottomBarFollowsScroll { scroll.canScrollForward }
    Column(
        modifier.fillMaxSize().verticalScroll(scroll)
            .padding(horizontal = 16.dp).padding(top = 20.dp, bottom = 96.dp + bottomBarHeight),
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
                Recent(current.dashboard.recent, current.today, onSeeAll, onOpenMovement)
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
                style = MaterialTheme.typography.titleLarge,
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
    val balance = moneyText(data.balance)
    val balanceColor by animateColorAsState(
        targetValue = if (data.balance < 0) colors.expenseOnHighlight else colors.textOnHighlight,
        animationSpec = tween(TUKI_ANIMATION_MILLIS),
        label = "balance",
    )
    Column(
        Modifier.fillMaxWidth().background(colors.highlight, RoundedCornerShape(28.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.home_balance), color = colors.secondaryOnHighlight)
        AutoFitAmount(
            text = moneyText(animatedCents(data.balance)),
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = balanceColor,
            // Un lector de pantalla lee el saldo, no las cifras intermedias.
            modifier = Modifier.clearAndSetSemantics { text = AnnotatedString(balance) },
            fitText = balance,
        )
        AutoFitAmount(
            text = stringResource(R.string.home_net, moneyText(data.net, withPlus = true)),
            style = MaterialTheme.typography.bodyLarge,
            color = if (data.net < 0) colors.expenseOnHighlight else colors.income,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Total(
                label = stringResource(R.string.home_income),
                effectCents = data.income,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
            VerticalDivider(Modifier.height(40.dp), color = colors.secondaryOnHighlight)
            Total(
                label = stringResource(R.string.home_expenses),
                effectCents = -data.expense,
                modifier = Modifier.weight(1f).padding(start = 12.dp),
            )
        }
    }
}

@Composable
private fun Total(label: String, effectCents: Long, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    Column(modifier) {
        Text(label, color = colors.secondaryOnHighlight)
        AutoFitAmount(
            text = moneyText(effectCents, withPlus = true),
            style = MaterialTheme.typography.labelLarge,
            color = if (effectCents < 0) colors.expenseOnHighlight else colors.income,
        )
    }
}

@Composable
private fun Recent(
    items: List<RecentMovement>,
    today: LocalDate,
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
    Column {
        items.forEach { item ->
            HorizontalDivider(thickness = 0.5.dp, color = TukiTheme.colors.border)
            RecentRow(item, today, onClick = { onOpenMovement(item.id) })
        }
    }
}

@Composable
private fun RecentRow(item: RecentMovement, today: LocalDate, onClick: () -> Unit) {
    val effect = item.balanceEffectCents
    val note = item.note?.takeIf { it.isNotBlank() }
    val day = dayLabel(item.date, today)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(
                onClickLabel = stringResource(R.string.movement_open),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.clearAndSetSemantics {}) { IconTile(item.icon) }
        Column(Modifier.weight(1f)) {
            Text(
                text = note ?: item.category,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                // Sin nota, la categoría ya es el título.
                text = if (note == null) day else "${item.category} · $day",
                style = MaterialTheme.typography.bodySmall,
                color = TukiTheme.colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = moneyText(effect, withPlus = true),
            style = if (isSmallExpense(effect)) {
                MaterialTheme.typography.bodyMedium
            } else {
                MaterialTheme.typography.labelLarge
            },
            color = movementTint(effect),
        )
    }
}
