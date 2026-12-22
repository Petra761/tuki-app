package bo.tuki.app.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.DarkTukiColors
import bo.tuki.app.core.designsystem.TUKI_ANIMATION_MILLIS
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.home.domain.Dashboard
import bo.tuki.app.feature.home.domain.Share
import bo.tuki.app.feature.movements.ui.moneyText

@Composable
internal fun Distribution(data: Dashboard) {
    var expenses by rememberSaveable { mutableStateOf(true) }
    val colors = TukiTheme.colors
    Selector(expenses) { expenses = it }
    val rows = data.distribution(expenses)
    val palette = palette(expenses, colors == DarkTukiColors)
    if (rows.isEmpty()) {
        val label = if (expenses) R.string.home_no_expense else R.string.home_no_income
        Text(stringResource(label), color = colors.textSecondary)
    } else {
        val drawnDonut = drawProgress(expenses)
        val positive = rows.first().fraction > 0
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 320.dp && LocalDensity.current.fontScale <= 1.1f && positive) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Donut(rows, palette, drawnDonut)
                    Legend(rows, palette, Modifier.weight(1f))
                }
            } else {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (positive) Donut(rows, palette, drawnDonut)
                    Legend(rows, palette, Modifier.fillMaxWidth())
                }
            }
        }
        if (rows.any { it.category.cents <= 0 }) {
            Text(
                stringResource(R.string.home_adjusted),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    val percent = data.spentPercent
    val drawn = drawProgress(data.spentPercent)
    if (percent == null) {
        Text(stringResource(R.string.home_no_ratio), color = colors.textSecondary)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.home_spent, percent))
            LinearProgressIndicator(
                progress = { (percent / 100f).coerceIn(0f, 1f) * drawn.value },
                modifier = Modifier.fillMaxWidth(),
                color = colors.expenseSmall,
                trackColor = colors.track,
            )
        }
    }
}

// De 0 a 1 al aparecer y cada vez que cambia `key`.
@Composable
private fun drawProgress(key: Any?): State<Float> {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(progress) { progress.animateTo(1f, tween(TUKI_ANIMATION_MILLIS)) }
    return progress.asState()
}

@Composable
private fun Selector(expenses: Boolean, select: (Boolean) -> Unit) {
    val colors = TukiTheme.colors
    val position by animateFloatAsState(if (expenses) 0f else 1f, label = "selector")
    BoxWithConstraints(
        Modifier.fillMaxWidth().background(colors.segmentTrack, CircleShape).padding(4.dp),
    ) {
        val width = maxWidth / 2
        Spacer(
            Modifier.matchParentSize().offset(x = width * position)
                .padding(end = width).background(colors.segmentThumb, CircleShape),
        )
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            listOf(true, false).forEach { expense ->
                val active = expense == expenses
                val label = if (expense) R.string.home_expenses else R.string.home_income
                Row(
                    Modifier.weight(1f).heightIn(min = 48.dp)
                        .selectable(active, role = Role.Tab, onClick = { select(expense) }),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (expense) "↓" else "↑",
                        color = if (expense) colors.expenseLarge else colors.income,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(label),
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun Donut(rows: List<Share>, palette: List<Color>, drawn: State<Float>) {
    val top = rows.first()
    Box(Modifier.size(146.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val width = 19.dp.toPx()
            val diameter = size.minDimension - width
            var start = -90f
            // Las porciones aparecen una tras otra: se dibuja hasta donde llegó el avance.
            val end = start + 360f * drawn.value
            rows.forEachIndexed { index, row ->
                val sweep = (360 * row.fraction).toFloat()
                val gap = if (row.fraction == 1.0) 0f else minOf(2.5f, sweep / 3)
                val visible = minOf(sweep - gap, end - start - gap / 2)
                if (sweep > 0 && visible > 0) {
                    drawArc(
                        color = shade(index, palette),
                        startAngle = start + gap / 2,
                        sweepAngle = visible,
                        useCenter = false,
                        topLeft = Offset(width / 2, width / 2),
                        size = Size(diameter, diameter),
                        style = Stroke(width),
                    )
                }
                start += sweep
            }
        }
        Column(Modifier.width(88.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${top.percent}%", fontWeight = FontWeight.Bold)
            Text(
                top.category.name,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Legend(rows: List<Share>, palette: List<Color>, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEachIndexed { index, share ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(
                    Modifier.padding(top = 4.dp).size(10.dp)
                        .background(shade(index, palette), CircleShape)
                        .border(1.dp, TukiTheme.colors.text.copy(alpha = 0.3f), CircleShape),
                )
                Column(Modifier.weight(1f)) {
                    Text(share.category.name, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${moneyText(share.category.balanceEffectCents, withPlus = true)} · " +
                            "${share.percent}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = TukiTheme.colors.textSecondary,
                    )
                }
            }
        }
    }
}

private fun shade(index: Int, palette: List<Color>): Color {
    if (index < palette.size) return palette[index]
    return lerp(palette.last(), Color.White, 1f - 1f / (index - 3))
}

private fun palette(expense: Boolean, dark: Boolean): List<Color> {
    val values = when {
        expense && dark -> listOf(0xFFF5452A, 0xFFF8603A, 0xFFFD8443, 0xFFFF9457, 0xFFFFB27C)
        expense -> listOf(0xFF9E2212, 0xFFC4301B, 0xFFE0622A, 0xFFF29A5C, 0xFFF8C9A4)
        dark -> listOf(0xFFC7F25A, 0xFFA9D645, 0xFF8BB838, 0xFF6D9A2C, 0xFF557E22)
        else -> listOf(0xFF2D5410, 0xFF4F8A1C, 0xFF86B83F, 0xFFBFDC8A, 0xFFDDEBB8)
    }
    return values.map { Color(it) }
}
