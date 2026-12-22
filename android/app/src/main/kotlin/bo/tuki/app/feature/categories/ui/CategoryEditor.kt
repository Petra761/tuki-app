package bo.tuki.app.feature.categories.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiFormHeader
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.categories.domain.CategoryDraft
import bo.tuki.app.feature.categories.domain.CategoryError
import bo.tuki.app.feature.movements.domain.MovementType

@Composable
internal fun CategoryEditor(vm: CategoriesViewModel, draft: CategoryDraft) {
    val editing = draft.id != null
    val title = if (editing) R.string.cat_edit else R.string.cat_new
    val colors = TukiTheme.colors
    TukiFormHeader(stringResource(title), onClose = vm::close)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            IconTile(draft.icon)
        }
        OutlinedTextField(
            value = draft.name,
            onValueChange = { if (it.length <= 30) vm.change(draft.copy(name = it)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !vm.busy,
            singleLine = true,
            label = { Text(stringResource(R.string.cat_name)) },
            isError = vm.failure?.reason == CategoryError.DUPLICATE,
            supportingText = { Text(stringResource(R.string.cat_limit, draft.name.length)) },
        )
        Text(stringResource(R.string.cat_type), fontWeight = FontWeight.Bold)
        if (editing) {
            val expense = draft.type == MovementType.EXPENSE
            val label = if (expense) R.string.movement_expense else R.string.movement_income
            Text(stringResource(label))
        } else {
            TypePicker(draft.type) { vm.change(draft.copy(type = it)) }
        }
        Text(stringResource(R.string.cat_icon), fontWeight = FontWeight.Bold)
        Column(Modifier.selectableGroup()) {
            categoryIcons.chunked(5).forEach { line ->
                Row(Modifier.fillMaxWidth()) {
                    line.forEach { icon ->
                        Box(
                            Modifier.weight(1f).heightIn(min = 52.dp)
                                .selectable(
                                    selected = draft.icon == icon.key,
                                    enabled = !vm.busy,
                                    role = Role.RadioButton,
                                ) { vm.change(draft.copy(icon = icon.key)) },
                            contentAlignment = Alignment.Center,
                        ) {
                            IconTile(icon.key, draft.icon == icon.key)
                        }
                    }
                    repeat(5 - line.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        FailureText(vm.failure)
        if (vm.busy) {
            CircularProgressIndicator()
            ProgressMessage()
        } else if (vm.failure?.reason == CategoryError.MISSING) {
            MainAction(R.string.action_close, vm::finish)
        } else {
            val retry = vm.failure?.reason == CategoryError.NETWORK
            if (retry) {
                MainAction(R.string.action_retry, if (vm.failedDelete) vm::askDelete else vm::save)
            } else {
                MainAction(R.string.cat_save, vm::save)
            }
            if (editing && !retry) {
                TextButton(onClick = vm::askDelete, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        painterResource(R.drawable.ic_trash),
                        null,
                        tint = colors.expenseOnHighlight,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.cat_delete), color = colors.expenseOnHighlight)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
internal fun CategoryDialogs(vm: CategoriesViewModel) {
    val prompt = vm.prompt ?: return
    val count = vm.failure?.count
    val title = when (prompt) {
        Prompt.DISCARD -> R.string.cat_discard
        Prompt.DELETE -> R.string.cat_delete
        Prompt.BLOCKED -> R.string.cat_blocked
    }
    val message = when (prompt) {
        Prompt.DISCARD -> stringResource(R.string.cat_discard_text)

        Prompt.DELETE -> stringResource(
            R.string.cat_delete_text,
            vm.items.find { it.id == vm.draft?.id }?.name.orEmpty(),
        )

        Prompt.BLOCKED -> if (count == null) {
            stringResource(R.string.cat_blocked_text)
        } else {
            pluralStringResource(R.plurals.cat_used, count, count)
        }
    }
    AlertDialog(
        onDismissRequest = vm::dismiss,
        containerColor = TukiTheme.colors.background,
        shape = TukiShapes.dialog,
        title = { Text(stringResource(title)) },
        text = { Text(message) },
        confirmButton = {
            TextButton(
                onClick = {
                    when (prompt) {
                        Prompt.DISCARD -> vm.finish()
                        Prompt.DELETE -> vm.delete()
                        Prompt.BLOCKED -> vm.dismiss()
                    }
                },
            ) {
                Text(
                    stringResource(if (prompt == Prompt.BLOCKED) R.string.cat_ok else title),
                    color = if (prompt ==
                        Prompt.BLOCKED
                    ) {
                        TukiTheme.colors.text
                    } else {
                        TukiTheme.colors.expenseOnHighlight
                    },
                )
            }
        },
        dismissButton = {
            if (prompt != Prompt.BLOCKED) {
                TextButton(onClick = vm::dismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

private data class CategoryIcon(val key: String, val image: Int, val label: Int)

private val categoryIcons = listOf(
    CategoryIcon("soup", R.drawable.ic_soup, R.string.cat_icon_soup),
    CategoryIcon("coffee", R.drawable.ic_coffee, R.string.cat_icon_coffee),
    CategoryIcon("shopping-cart", R.drawable.ic_shopping_cart, R.string.cat_icon_shopping_cart),
    CategoryIcon("bus", R.drawable.ic_bus, R.string.cat_icon_bus),
    CategoryIcon("car", R.drawable.ic_car, R.string.cat_icon_car),
    CategoryIcon("home", R.drawable.ic_home, R.string.cat_icon_home),
    CategoryIcon("bulb", R.drawable.ic_bulb, R.string.cat_icon_bulb),
    CategoryIcon("wifi", R.drawable.ic_wifi, R.string.cat_icon_wifi),
    CategoryIcon("heart", R.drawable.ic_heart, R.string.cat_icon_heart),
    CategoryIcon("school", R.drawable.ic_school, R.string.cat_icon_school),
    CategoryIcon("gift", R.drawable.ic_gift, R.string.cat_icon_gift),
    CategoryIcon("shirt", R.drawable.ic_shirt, R.string.cat_icon_shirt),
    CategoryIcon("movie", R.drawable.ic_movie, R.string.cat_icon_movie),
    CategoryIcon("plane", R.drawable.ic_plane, R.string.cat_icon_plane),
    CategoryIcon("ball-football", R.drawable.ic_ball_football, R.string.cat_icon_ball_football),
    CategoryIcon("paw", R.drawable.ic_paw, R.string.cat_icon_paw),
    CategoryIcon("tool", R.drawable.ic_tool, R.string.cat_icon_tool),
    CategoryIcon("shopping-bag", R.drawable.ic_shopping_bag, R.string.cat_icon_shopping_bag),
    CategoryIcon("cash", R.drawable.ic_cash, R.string.cat_icon_cash),
    CategoryIcon("briefcase", R.drawable.ic_briefcase, R.string.cat_icon_briefcase),
    CategoryIcon("bike", R.drawable.ic_bike, R.string.cat_icon_bike),
    CategoryIcon("device-laptop", R.drawable.ic_device_laptop, R.string.cat_icon_device_laptop),
    CategoryIcon("pig-money", R.drawable.ic_pig_money, R.string.cat_icon_pig_money),
    CategoryIcon("dots", R.drawable.ic_dots, R.string.cat_icon_dots),
)

// Dibujo de un ícono de categoría; uno desconocido usa el genérico.
@DrawableRes
internal fun categoryIconImage(key: String): Int =
    categoryIcons.firstOrNull { it.key == key }?.image ?: R.drawable.ic_category

@Composable
internal fun IconTile(key: String, selected: Boolean = false) {
    val icon = categoryIcons.firstOrNull { it.key == key }
    val colors = TukiTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier.size(44.dp)
            .background(if (selected) colors.lime else colors.surface, shape)
            .border(
                if (selected) 2.dp else 1.dp,
                if (selected) colors.text else colors.border,
                shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon?.image ?: R.drawable.ic_category),
            contentDescription = stringResource(icon?.label ?: R.string.cat_icon),
            tint = if (selected) colors.textOnLime else colors.text,
        )
    }
}
