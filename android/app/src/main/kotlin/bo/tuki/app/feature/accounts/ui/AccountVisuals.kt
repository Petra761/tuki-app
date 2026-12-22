package bo.tuki.app.feature.accounts.ui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.feature.accounts.domain.AccountKind

// Las cuatro categorías son fijas. La forma y el tono distinguen cada tarjeta; el
// color no se usa como única señal.
@Composable
internal fun sectionTitle(kind: AccountKind): String = when (kind) {
    AccountKind.CASH -> stringResource(R.string.accounts_section_cash)
    AccountKind.CARD -> stringResource(R.string.accounts_section_cards)
    AccountKind.DIGITAL_WALLET -> stringResource(R.string.accounts_section_wallets)
    AccountKind.PERSON -> stringResource(R.string.accounts_section_people)
}

@DrawableRes
internal fun sectionIcon(kind: AccountKind): Int = when (kind) {
    AccountKind.CASH -> R.drawable.ic_wallet
    AccountKind.CARD -> R.drawable.ic_credit_card
    AccountKind.DIGITAL_WALLET -> R.drawable.ic_device_mobile
    AccountKind.PERSON -> R.drawable.ic_users
}

@Composable
internal fun sectionContainerColor(kind: AccountKind): Color {
    val colors = TukiTheme.colors
    return when (kind) {
        AccountKind.CASH -> colors.highlight
        AccountKind.CARD -> colors.segmentTrack
        AccountKind.DIGITAL_WALLET -> colors.surface
        AccountKind.PERSON -> colors.surface
    }
}

@Composable
internal fun addTileLabel(kind: AccountKind): String = when (kind) {
    AccountKind.PERSON -> stringResource(R.string.accounts_add_person)
    else -> stringResource(R.string.accounts_add)
}

// En el formulario las etiquetas son singular, como en el prototipo de nueva cuenta.
@Composable
internal fun formCategoryLabel(kind: AccountKind): String = when (kind) {
    AccountKind.CASH -> stringResource(R.string.accounts_section_cash)
    AccountKind.CARD -> stringResource(R.string.account_category_card)
    AccountKind.DIGITAL_WALLET -> stringResource(R.string.account_category_wallet)
    AccountKind.PERSON -> stringResource(R.string.account_category_person)
}

@Composable
internal fun namePlaceholder(kind: AccountKind): String = when (kind) {
    AccountKind.CASH -> stringResource(R.string.account_name_placeholder_cash)
    AccountKind.CARD -> stringResource(R.string.account_name_placeholder_card)
    AccountKind.DIGITAL_WALLET -> stringResource(R.string.account_name_placeholder_wallet)
    AccountKind.PERSON -> stringResource(R.string.account_name_placeholder_person)
}

@Composable
internal fun directionPositiveLabel(kind: AccountKind): String = when (kind) {
    AccountKind.PERSON -> stringResource(R.string.account_direction_owes_me)
    else -> stringResource(R.string.account_direction_have)
}

@Composable
internal fun directionNegativeLabel(kind: AccountKind): String = when (kind) {
    AccountKind.PERSON -> stringResource(R.string.account_direction_i_owe)
    else -> stringResource(R.string.account_direction_owe)
}
