package bo.tuki.app.core.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import bo.tuki.app.feature.accounts.ui.AccountsRoute
import bo.tuki.app.feature.accounts.ui.AccountsScreen
import bo.tuki.app.feature.accounts.ui.EditAccountRoute
import bo.tuki.app.feature.accounts.ui.EditAccountScreen
import bo.tuki.app.feature.accounts.ui.NewAccountRoute
import bo.tuki.app.feature.accounts.ui.NewAccountScreen
import bo.tuki.app.feature.auth.ui.LoginRoute
import bo.tuki.app.feature.auth.ui.LoginScreen
import bo.tuki.app.feature.auth.ui.WelcomeRoute
import bo.tuki.app.feature.auth.ui.WelcomeScreen
import bo.tuki.app.feature.categories.ui.CategoriesRoute
import bo.tuki.app.feature.categories.ui.CategoriesScreen
import bo.tuki.app.feature.home.ui.HomeRoute
import bo.tuki.app.feature.home.ui.HomeScreen
import bo.tuki.app.feature.more.ui.MoreRoute
import bo.tuki.app.feature.more.ui.MoreScreen
import bo.tuki.app.feature.more.ui.ProfileRoute
import bo.tuki.app.feature.more.ui.ProfileScreen
import bo.tuki.app.feature.movements.domain.Movement
import bo.tuki.app.feature.movements.domain.MovementType
import bo.tuki.app.feature.movements.ui.EditMovementRoute
import bo.tuki.app.feature.movements.ui.MovementDetailRoute
import bo.tuki.app.feature.movements.ui.MovementDetailScreen
import bo.tuki.app.feature.movements.ui.MovementFormScreen
import bo.tuki.app.feature.movements.ui.MovementsRoute
import bo.tuki.app.feature.movements.ui.MovementsScreen
import bo.tuki.app.feature.movements.ui.NewMovementRoute
import bo.tuki.app.navigateToMovementsOf
import bo.tuki.app.navigateToTab

// Mapa de pantallas de la app. Cada módulo agrega aquí sus rutas; las rutas son
// objetos @Serializable que viven junto a su pantalla, en feature/<nombre>/ui.
@Composable
fun TukiNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: Any = HomeRoute,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { tukiEnter(isBack = false) },
        exitTransition = { tukiExit(isBack = false) },
        popEnterTransition = { tukiEnter(isBack = true) },
        popExitTransition = { tukiExit(isBack = true) },
    ) {
        composable<WelcomeRoute> {
            WelcomeScreen(
                onContinueWithEmail = {
                    navController.navigate(LoginRoute) { launchSingleTop = true }
                },
            )
        }
        composable<LoginRoute> {
            LoginScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable<HomeRoute> {
            HomeScreen(
                onOpenMovement = { id -> navController.openMovement(id) },
                onSeeAll = { navController.navigateToTab(TopLevelDestination.MOVEMENTS) },
                onOpenSync = { navController.navigateToTab(TopLevelDestination.MORE) },
            )
        }
        composable<MovementsRoute> { entry ->
            MovementsScreen(
                onOpenMovement = { id -> navController.openMovement(id) },
                onEditMovement = navController::editMovement,
                accountId = entry.toRoute<MovementsRoute>().accountId,
                snackbar = snackbar,
                onOpenSync = { navController.navigateToTab(TopLevelDestination.MORE) },
            )
        }
        composable<AccountsRoute> {
            AccountsScreen(
                onOpenNewAccount = { kind ->
                    navController.navigate(NewAccountRoute(kind?.code)) { launchSingleTop = true }
                },
                onEditAccount = { accountId ->
                    navController.navigate(EditAccountRoute(accountId)) { launchSingleTop = true }
                },
                onOpenMovements = { accountId -> navController.navigateToMovementsOf(accountId) },
                onOpenSync = { navController.navigateToTab(TopLevelDestination.MORE) },
            )
        }
        composable<MoreRoute> {
            MoreScreen(
                onCategories = {
                    navController.navigate(CategoriesRoute) { launchSingleTop = true }
                },
                onProfile = {
                    navController.navigate(ProfileRoute) { launchSingleTop = true }
                },
                onReLogin = {
                    navController.navigate(LoginRoute) { launchSingleTop = true }
                },
                onFixMovement = { change ->
                    val type = when (change.operation.type) {
                        "income" -> MovementType.INCOME
                        else -> MovementType.EXPENSE
                    }
                    navController.navigate(NewMovementRoute(type.name, change.id)) {
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<ProfileRoute> {
            ProfileScreen(onBack = { navController.popBackStack() })
        }
        composable<CategoriesRoute> {
            CategoriesScreen(onBack = { navController.popBackStack() })
        }
        composable<NewAccountRoute> { entry ->
            NewAccountScreen(
                kind = entry.toRoute<NewAccountRoute>().kind,
                onClose = { navController.popBackStack() },
            )
        }
        composable<EditAccountRoute> { entry ->
            EditAccountScreen(
                accountId = entry.toRoute<EditAccountRoute>().accountId,
                onClose = { navController.popBackStack() },
            )
        }
        composable<NewMovementRoute> { entry ->
            val route = entry.toRoute<NewMovementRoute>()
            MovementFormScreen(
                typeName = route.typeName,
                rejectedId = route.rejectedId,
                onClose = { navController.popBackStack() },
            )
        }
        composable<MovementDetailRoute> { entry ->
            MovementDetailScreen(
                movementId = entry.toRoute<MovementDetailRoute>().movementId,
                onBack = { navController.popBackStack() },
                onEdit = navController::editMovement,
            )
        }
        composable<EditMovementRoute> { entry ->
            val route = entry.toRoute<EditMovementRoute>()
            MovementFormScreen(
                typeName = route.typeName,
                movementId = route.movementId,
                onClose = { navController.popBackStack() },
            )
        }
    }
}

private fun NavHostController.openMovement(id: String) =
    navigate(MovementDetailRoute(id)) { launchSingleTop = true }

private fun NavHostController.editMovement(movement: Movement) =
    navigate(EditMovementRoute(movement.id, movement.type.name)) { launchSingleTop = true }
