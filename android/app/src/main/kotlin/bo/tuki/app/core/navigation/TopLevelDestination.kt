package bo.tuki.app.core.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import bo.tuki.app.R
import bo.tuki.app.feature.accounts.ui.AccountsRoute
import bo.tuki.app.feature.home.ui.HomeRoute
import bo.tuki.app.feature.more.ui.MoreRoute
import bo.tuki.app.feature.movements.ui.MovementsRoute

// Los cuatro destinos de la barra inferior, en su orden (wireframe de navegación).
enum class TopLevelDestination(
    val route: Any,
    @param:StringRes val label: Int,
    @param:StringRes val title: Int,
    @param:DrawableRes val icon: Int,
    // Si muestra el botón `+` para registrar un movimiento.
    val showsAddButton: Boolean = false,
) {
    HOME(
        HomeRoute,
        R.string.nav_home,
        R.string.title_home,
        R.drawable.ic_home,
        showsAddButton = true,
    ),
    MOVEMENTS(
        MovementsRoute(),
        R.string.nav_movements,
        R.string.title_movements,
        R.drawable.ic_list,
        showsAddButton = true,
    ),
    ACCOUNTS(AccountsRoute, R.string.nav_accounts, R.string.title_accounts, R.drawable.ic_wallet),
    MORE(MoreRoute, R.string.nav_more, R.string.title_more, R.drawable.ic_dots),
}
