package bo.tuki.app.feature.categories.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.categories.domain.CategoryError
import bo.tuki.app.feature.categories.domain.CategoryFailure
import bo.tuki.app.feature.movements.domain.MovementType
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable
data object CategoriesRoute

@Composable
internal fun CategoriesScreen(onBack: () -> Unit, vm: CategoriesViewModel = koinViewModel()) {
    val draft = vm.draft
    BackHandler(enabled = draft != null) { vm.close() }
    Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        if (draft == null) {
            CategoryList(vm, onBack)
        } else {
            CategoryEditor(vm, draft)
        }
    }
    CategoryDialogs(vm)
}

@Composable
private fun CategoryList(vm: CategoriesViewModel, onBack: () -> Unit) {
    val colors = TukiTheme.colors
    val rows = vm.items.filter { it.type == vm.type }
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_arrow_left), stringResource(R.string.action_back))
        }
        Text(stringResource(R.string.cat_title), style = MaterialTheme.typography.titleLarge)
    }
    Column(Modifier.padding(horizontal = 16.dp)) {
        TypePicker(vm.type, vm::select)
        Spacer(Modifier.height(12.dp))
        when {
            vm.busy -> LoadingRows()

            vm.failure != null -> {
                FailureText(vm.failure)
                TextButton(onClick = vm::reload) { Text(stringResource(R.string.action_retry)) }
            }

            else -> {
                if (rows.isEmpty()) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(painterResource(R.drawable.ic_category), null, Modifier.size(40.dp))
                        Text(
                            stringResource(R.string.cat_empty),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(stringResource(R.string.cat_start), color = colors.textSecondary)
                    }
                } else {
                    LazyColumn(Modifier.weight(1f)) {
                        items(rows, key = { it.id }) { item ->
                            Row(
                                Modifier.fillMaxWidth().clickable {
                                    vm.open(item)
                                }.padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconTile(item.icon)
                                Column(Modifier.padding(start = 12.dp)) {
                                    Text(item.name, fontWeight = FontWeight.SemiBold)
                                    val count = item.monthMovementCount
                                    Text(
                                        pluralStringResource(R.plurals.cat_month, count, count),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
                MainAction(R.string.cat_new) { vm.open() }
            }
        }
    }
}

@Composable
internal fun TypePicker(selected: MovementType, onPick: (MovementType) -> Unit) {
    val colors = TukiTheme.colors
    Row(
        Modifier.fillMaxWidth().selectableGroup().background(
            colors.segmentTrack,
            TukiShapes.pill,
        ).padding(4.dp),
    ) {
        MovementType.entries.forEach { type ->
            val active = selected == type
            val label = if (type ==
                MovementType.EXPENSE
            ) {
                R.string.cat_expense
            } else {
                R.string.cat_income
            }
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp)
                    .background(if (active) colors.lime else colors.segmentTrack, TukiShapes.pill)
                    .selectable(active, role = Role.RadioButton) { onPick(type) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(label),
                    color = if (active) colors.textOnLime else colors.text,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
internal fun MainAction(label: Int, onClick: () -> Unit) {
    val colors = TukiTheme.colors
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).heightIn(min = 52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.lime,
            contentColor = colors.textOnLime,
        ),
        shape = TukiShapes.pill,
    ) {
        Text(stringResource(label), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LoadingRows() {
    val transition = rememberInfiniteTransition(label = "categories")
    val opacity by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "opacity",
    )
    repeat(5) {
        Spacer(
            Modifier.fillMaxWidth().padding(vertical = 6.dp).height(54.dp)
                .background(
                    TukiTheme.colors.track.copy(alpha = opacity),
                    RoundedCornerShape(14.dp),
                ),
        )
    }
    ProgressMessage()
}

@Composable
internal fun ProgressMessage() {
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(8000)
        slow = true
    }
    Text(stringResource(if (slow) R.string.cat_slow else R.string.cat_progress))
}

@Composable
internal fun FailureText(error: CategoryFailure?) {
    val id = when (error?.reason) {
        CategoryError.INVALID -> R.string.cat_invalid
        CategoryError.DUPLICATE -> R.string.cat_duplicate
        CategoryError.NETWORK -> R.string.cat_network
        CategoryError.MISSING -> R.string.cat_missing
        CategoryError.UNKNOWN -> R.string.cat_error
        CategoryError.IN_USE, null -> return
    }
    Text(stringResource(id), color = TukiTheme.colors.expenseOnHighlight)
}
