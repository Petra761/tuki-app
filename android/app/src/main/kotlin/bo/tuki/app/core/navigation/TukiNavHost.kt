package bo.tuki.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import bo.tuki.app.feature.accounts.ui.AccountsRoute
import bo.tuki.app.feature.accounts.ui.AccountsScreen
import bo.tuki.app.feature.auth.ui.EmailAuthRoute
import bo.tuki.app.feature.auth.ui.EmailAuthRouteScreen
import bo.tuki.app.feature.auth.ui.WelcomeRoute
import bo.tuki.app.feature.auth.ui.WelcomeScreen
import bo.tuki.app.feature.home.ui.HomeRoute
import bo.tuki.app.feature.home.ui.HomeScreen
import bo.tuki.app.feature.more.ui.MoreRoute
import bo.tuki.app.feature.more.ui.MoreScreen
import bo.tuki.app.feature.movements.ui.MovementsRoute
import bo.tuki.app.feature.movements.ui.MovementsScreen
import bo.tuki.app.feature.movements.ui.NewMovementRoute
import bo.tuki.app.feature.movements.ui.NewMovementScreen

// Mapa de pantallas de la app. Cada módulo agrega aquí sus rutas; las rutas son
// objetos @Serializable que viven junto a su pantalla, en feature/<nombre>/ui.
@Composable
fun TukiNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = WelcomeRoute,
        modifier = modifier,
    ) {
        composable<WelcomeRoute> {
            WelcomeScreen(
                onContinueWithEmail = {
                    navController.navigate(EmailAuthRoute) { launchSingleTop = true }
                },
            )
        }
        composable<EmailAuthRoute> {
            EmailAuthRouteScreen(
                onBack = { navController.popBackStack() },
                onAuthenticated = {
                    navController.navigate(HomeRoute) {
                        popUpTo(WelcomeRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<HomeRoute> { HomeScreen() }
        composable<MovementsRoute> { MovementsScreen() }
        composable<AccountsRoute> { AccountsScreen() }
        composable<MoreRoute> { MoreScreen() }
        composable<NewMovementRoute> { entry ->
            NewMovementScreen(
                type = entry.toRoute<NewMovementRoute>().type,
                onClose = { navController.popBackStack() },
            )
        }
    }
}
