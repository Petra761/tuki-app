package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiColors
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.MoneyCents

// Alto mínimo común, para que las tarjetas de una misma fila queden parejas.
internal val ACCOUNT_TILE_MIN_HEIGHT = 120.dp
private val TILE_PADDING = 12.dp

// Lo que ocupa el dibujo del lápiz junto al monto.
private val PENCIL_SPACE = 25.dp

// Tarjeta de cuenta. Cada categoría se reconoce por su forma y por su detalle:
// billetera, chip, celular o avatar. El saldo nunca se corta.
@Composable
internal fun AccountTile(
    account: Account,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
) {
    val colors = TukiTheme.colors
    val kind = account.kind
    val symbol = stringResource(R.string.currency_symbol)
    val amount = MoneyCents.format(
        cents = account.balanceCents,
        currencySymbol = symbol,
        showPositiveSign = kind == AccountKind.PERSON && account.balanceCents >= 0,
    )
    val relation = if (account.balanceCents < 0) {
        stringResource(R.string.accounts_you_owe)
    } else {
        stringResource(R.string.accounts_owes_you)
    }
    val description = if (kind == AccountKind.PERSON) {
        stringResource(R.string.accounts_person_tile_description, account.name, relation, amount)
    } else {
        stringResource(R.string.accounts_tile_description, account.name, amount)
    }
    val negativeColor = if (kind == AccountKind.CASH) {
        colors.expenseOnHighlight
    } else {
        colors.expenseLarge
    }
    val amountColor = when {
        account.balanceCents < 0 -> negativeColor
        kind == AccountKind.PERSON -> colors.income
        else -> colors.text
    }

    val shape = when (kind) {
        AccountKind.CASH -> RoundedCornerShape(
            topStart = 10.dp,
            topEnd = 22.dp,
            bottomEnd = 22.dp,
            bottomStart = 10.dp,
        )

        AccountKind.CARD -> TukiShapes.tile

        AccountKind.DIGITAL_WALLET -> RoundedCornerShape(22.dp)

        AccountKind.PERSON -> TukiShapes.highlightCard
    }
    val background = when (kind) {
        AccountKind.CASH -> colors.highlight
        AccountKind.CARD -> colors.segmentTrack
        AccountKind.DIGITAL_WALLET -> colors.surface
        AccountKind.PERSON -> colors.surface
    }
    val borderWidth = if (kind == AccountKind.DIGITAL_WALLET) 3.dp else 0.5.dp
    val borderColor = if (kind == AccountKind.DIGITAL_WALLET) colors.track else colors.border

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ACCOUNT_TILE_MIN_HEIGHT)
            .clip(shape)
            .background(background)
            .then(
                if (kind == AccountKind.CASH) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = colors.textSecondary.copy(alpha = 0.35f),
                            topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                            size = Size(size.width - 6.dp.toPx(), size.height - 6.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                            style = Stroke(
                                width = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f),
                            ),
                        )
                    }
                } else {
                    Modifier
                },
            )
            .border(width = borderWidth, color = borderColor, shape = shape)
            .then(
                if (preview) {
                    Modifier
                } else {
                    Modifier.clickable(onClickLabel = description) {
                        onOpen()
                    }
                },
            )
            .padding(TILE_PADDING),
    ) {
        when (kind) {
            AccountKind.CASH -> CashDetails(colors = colors)
            AccountKind.CARD -> CardDetails(colors = colors)
            AccountKind.DIGITAL_WALLET -> WalletDetails(colors = colors)
            AccountKind.PERSON -> Unit
        }

        if (kind == AccountKind.PERSON) {
            PersonContent(
                account = account,
                amount = amount,
                amountColor = amountColor,
                relation = relation,
                onEdit = if (preview) null else onEdit,
            )
        } else {
            AccountContent(
                account = account,
                amount = amount,
                amountColor = amountColor,
                onEdit = if (preview) null else onEdit,
                nameEndPadding = if (kind == AccountKind.CASH) 22.dp else 0.dp,
                nameTopPadding = when (kind) {
                    AccountKind.CARD -> 26.dp
                    AccountKind.DIGITAL_WALLET -> 18.dp
                    else -> 0.dp
                },
            )
        }
    }
}

@Composable
private fun AccountContent(
    account: Account,
    amount: String,
    amountColor: Color,
    onEdit: (() -> Unit)?,
    nameEndPadding: Dp,
    nameTopPadding: Dp,
) {
    val colors = TukiTheme.colors
    Box(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.heightIn(min = ACCOUNT_TILE_MIN_HEIGHT - TILE_PADDING * 2),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.padding(top = nameTopPadding, bottom = 8.dp)) {
                Text(
                    text = account.name,
                    modifier = Modifier.padding(end = nameEndPadding),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!account.includeInTotal) {
                    Text(
                        text = stringResource(R.string.accounts_excluded_from_total),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            AutoFitAmount(
                text = amount,
                style = MaterialTheme.typography.labelLarge,
                color = amountColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = if (onEdit == null) 0.dp else PENCIL_SPACE),
            )
        }
        // Fuera de la fila del monto: su área de toque de 48 dp le quitaría ancho y lo cortaría.
        if (onEdit != null) {
            EditAccountButton(
                onClick = onEdit,
                contentDescription = stringResource(R.string.accounts_edit_account),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = TILE_PADDING, y = TILE_PADDING),
            )
        }
    }
}

@Composable
private fun PersonContent(
    account: Account,
    amount: String,
    amountColor: Color,
    relation: String,
    onEdit: (() -> Unit)?,
) {
    val colors = TukiTheme.colors
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.lime),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = account.name.take(1).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textOnLime,
                )
            }
            Text(
                text = account.name,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            AutoFitAmount(
                text = amount,
                style = MaterialTheme.typography.labelLarge,
                color = amountColor,
                textAlign = TextAlign.Center,
            )
            Text(
                text = relation,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
            )
            if (!account.includeInTotal) {
                Text(
                    text = stringResource(R.string.accounts_excluded_from_total),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                )
            }
        }
        if (onEdit != null) {
            EditAccountButton(
                onClick = onEdit,
                contentDescription = stringResource(R.string.accounts_edit_account),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = TILE_PADDING, y = -TILE_PADDING),
            )
        }
    }
}

@Composable
private fun EditAccountButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier.size(48.dp)) {
        Icon(
            painter = painterResource(R.drawable.ic_pencil),
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp),
            tint = TukiTheme.colors.textSecondary,
        )
    }
}

// Correa de la billetera, pegada al borde y por encima del lápiz.
@Composable
private fun BoxScope.CashDetails(colors: TukiColors) {
    Box(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = TILE_PADDING)
            .padding(top = 4.dp)
            .width(24.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(topStart = 13.dp, bottomStart = 13.dp))
            .background(colors.lime),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(colors.textOnLime),
        )
    }
}

@Composable
private fun BoxScope.CardDetails(colors: TukiColors) {
    Box(
        modifier = Modifier
            .align(Alignment.TopStart)
            .size(width = 24.dp, height = 18.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(colors.lime),
    )
    Icon(
        painter = painterResource(R.drawable.ic_wifi),
        contentDescription = null,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .size(18.dp)
            .rotate(90f),
        tint = colors.textSecondary,
    )
}

@Composable
private fun BoxScope.WalletDetails(colors: TukiColors) {
    Box(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .width(38.dp)
            .height(8.dp)
            .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(colors.track),
    )
    Icon(
        painter = painterResource(R.drawable.ic_qrcode),
        contentDescription = null,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .size(18.dp),
        tint = colors.textSecondary,
    )
}
