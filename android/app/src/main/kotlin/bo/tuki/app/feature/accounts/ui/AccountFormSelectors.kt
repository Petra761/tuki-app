package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.domain.AccountKind

// Cuatro opciones tipo radio. La elegida lleva fondo lima, borde oscuro y marca:
// el color nunca es la única señal.
@Composable
internal fun AccountCategorySelector(
    selectedKind: AccountKind,
    onSelect: (AccountKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AccountKind.entries.forEach { kind ->
            val isSelected = kind == selectedKind
            val label = formCategoryLabel(kind)
            val mosaic = RoundedCornerShape(15.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 60.dp)
                    .clickable(onClickLabel = label) { onSelect(kind) }
                    .semantics {
                        role = Role.RadioButton
                        selected = isSelected
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 38.dp)
                        .clip(mosaic)
                        .background(if (isSelected) colors.lime else colors.surface)
                        .border(
                            width = if (isSelected) 2.dp else 0.5.dp,
                            color = if (isSelected) colors.text else colors.border,
                            shape = mosaic,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(sectionIcon(kind)),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (isSelected) colors.textOnLime else colors.text,
                    )
                    if (isSelected) {
                        Icon(
                            painter = painterResource(R.drawable.ic_circle_check),
                            contentDescription = null,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(12.dp),
                            tint = colors.textOnLime,
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (isSelected) colors.text else colors.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

// Selector de sentido, arriba del monto para que el teclado no lo tape.
@Composable
internal fun AccountDirectionSelector(
    kind: AccountKind,
    isPositiveValue: Boolean,
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TukiShapes.pill)
            .background(colors.segmentTrack)
            .padding(3.dp),
    ) {
        listOf(true, false).forEach { positive ->
            val isSelected = positive == isPositiveValue
            val label = if (positive) {
                directionPositiveLabel(kind)
            } else {
                directionNegativeLabel(kind)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .clip(TukiShapes.pill)
                    .background(if (isSelected) colors.segmentThumb else colors.segmentTrack)
                    .then(
                        if (isSelected) {
                            Modifier.border(0.5.dp, colors.border, TukiShapes.pill)
                        } else {
                            Modifier
                        },
                    )
                    .clickable(onClickLabel = label) { onSelect(positive) }
                    .semantics {
                        role = Role.RadioButton
                        selected = isSelected
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (isSelected) colors.text else colors.textSecondary,
                )
            }
        }
    }
}
