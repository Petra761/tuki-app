package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.MoneyCents

// Encabezado plegable: icono, nombre, conteo, suma (oculta si no hay cuentas) y flecha.
@Composable
internal fun AccountSectionHeader(
    kind: AccountKind,
    count: Int,
    sumCents: Long,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val corner = RoundedCornerShape(10.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(TukiShapes.tile)
            .clickable { onToggle() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(corner)
                .background(sectionContainerColor(kind))
                .border(width = 0.5.dp, color = colors.border, shape = corner),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(sectionIcon(kind)),
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = colors.text,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = sectionTitle(kind),
            style = MaterialTheme.typography.titleMedium,
            color = colors.text,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (count == 0) {
                stringResource(R.string.accounts_no_accounts_section)
            } else {
                count.toString()
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (count > 0) {
            AutoFitAmount(
                text = MoneyCents.format(sumCents, stringResource(R.string.currency_symbol)),
                style = MaterialTheme.typography.labelLarge,
                color = if (sumCents < 0) colors.expenseLarge else colors.text,
                modifier = Modifier.widthIn(max = 120.dp),
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            painter = painterResource(
                if (expanded) R.drawable.ic_chevron_up else R.drawable.ic_chevron_down,
            ),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = colors.textSecondary,
        )
    }
}
