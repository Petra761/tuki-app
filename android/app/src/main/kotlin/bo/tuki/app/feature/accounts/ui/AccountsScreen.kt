package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.BottomBarFollowsScroll
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.designsystem.bottomBarHeight
import bo.tuki.app.core.offline.SyncStatusPill
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.MoneyCents
import org.koin.androidx.compose.koinViewModel

// Pantalla Cuentas: balance total y cuatro secciones fijas con tarjetas en dos
// columnas. El botón `+` vive en esta cabecera, no en el FAB global.
@Composable
fun AccountsScreen(
    onOpenNewAccount: (AccountKind?) -> Unit,
    onEditAccount: (String) -> Unit,
    onOpenMovements: (String) -> Unit,
    modifier: Modifier = Modifier,
    onOpenSync: () -> Unit = {},
    viewModel: AccountsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val error = state.error
    LifecycleResumeEffect(viewModel) {
        viewModel.load()
        onPauseOrDispose {}
    }

    val grid = rememberLazyGridState()
    val hasList = !state.isLoading && error == null && state.accounts.isNotEmpty()
    BottomBarFollowsScroll { hasList && grid.canScrollForward }
    val aboveBar = Modifier.padding(bottom = bottomBarHeight)

    Column(modifier = modifier.fillMaxSize()) {
        AccountsHeader(onAdd = { onOpenNewAccount(null) }, onOpenSync = onOpenSync)
        when {
            state.isLoading -> AccountsSkeleton(aboveBar)

            error != null -> AccountsErrorState(
                error = error,
                onRetry = viewModel::retry,
                modifier = aboveBar,
            )

            state.accounts.isEmpty() -> AccountsEmptyState(
                onCreate = { onOpenNewAccount(null) },
                modifier = aboveBar,
            )

            else -> AccountsList(
                state = state,
                grid = grid,
                onToggleSection = viewModel::onToggleSection,
                onOpenNewAccount = onOpenNewAccount,
                onEditAccount = onEditAccount,
                onOpenMovements = onOpenMovements,
            )
        }
    }
}

@Composable
private fun AccountsHeader(onAdd: () -> Unit, onOpenSync: () -> Unit) {
    val colors = TukiTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.title_accounts),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = colors.text,
        )
        Spacer(modifier = Modifier.weight(1f))
        SyncStatusPill(onClick = onOpenSync, modifier = Modifier.padding(end = 8.dp))
        IconButton(
            onClick = onAdd,
            modifier = Modifier
                .size(48.dp)
                .border(width = 0.5.dp, color = colors.border, shape = CircleShape),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = stringResource(R.string.accounts_add_account),
                modifier = Modifier.size(22.dp),
                tint = colors.text,
            )
        }
    }
}

@Composable
private fun AccountsList(
    state: AccountsUiState,
    grid: LazyGridState,
    onToggleSection: (AccountKind) -> Unit,
    onOpenNewAccount: (AccountKind) -> Unit,
    onEditAccount: (String) -> Unit,
    onOpenMovements: (String) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        state = grid,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 24.dp + bottomBarHeight,
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "balance", span = { GridItemSpan(2) }) {
            BalanceHero(totalBalanceCents = state.totalBalanceCents)
        }
        AccountKind.entries.forEach { kind ->
            val accounts = state.accountsOf(kind)
            item(key = "section-$kind", span = { GridItemSpan(2) }) {
                AccountSectionHeader(
                    kind = kind,
                    count = accounts.size,
                    sumCents = state.sumOf(kind),
                    expanded = state.isExpanded(kind),
                    onToggle = { onToggleSection(kind) },
                )
            }
            if (state.isExpanded(kind)) {
                items(items = accounts, key = { it.id }) { account ->
                    AccountTile(
                        account = account,
                        onOpen = { onOpenMovements(account.id) },
                        onEdit = { onEditAccount(account.id) },
                    )
                }
                item(key = "add-$kind") {
                    AccountAddTile(kind = kind, onClick = { onOpenNewAccount(kind) })
                }
            }
        }
    }
}

@Composable
private fun BalanceHero(totalBalanceCents: Long) {
    val colors = TukiTheme.colors
    val amount = MoneyCents.format(totalBalanceCents, stringResource(R.string.currency_symbol))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TukiShapes.highlightCard)
            .background(colors.highlight)
            .border(width = 0.5.dp, color = colors.border, shape = TukiShapes.highlightCard)
            .padding(18.dp),
    ) {
        Column {
            Text(
                text = stringResource(R.string.accounts_total_balance),
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryOnHighlight,
            )
            Spacer(modifier = Modifier.height(8.dp))
            AutoFitAmount(
                text = amount,
                style = MaterialTheme.typography.displayMedium,
                color = if (totalBalanceCents < 0) {
                    colors.expenseOnHighlight
                } else {
                    colors.textOnHighlight
                },
            )
        }
    }
}
