package bo.tuki.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import bo.tuki.app.core.designsystem.LocalTukiBottomBarState
import bo.tuki.app.core.designsystem.TukiAddButton
import bo.tuki.app.core.designsystem.TukiBottomBar
import bo.tuki.app.core.designsystem.TukiBottomBarItem
import bo.tuki.app.core.designsystem.TukiBottomBarState
import bo.tuki.app.core.designsystem.TukiShapes
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.navigation.TopLevelDestination
import bo.tuki.app.core.navigation.TukiNavHost
import bo.tuki.app.core.network.SessionManager
import bo.tuki.app.core.offline.SyncCoordinator
import bo.tuki.app.feature.auth.ui.LoginRoute
import bo.tuki.app.feature.auth.ui.WelcomeRoute
import bo.tuki.app.feature.home.ui.HomeRoute
import bo.tuki.app.feature.more.domain.GetProfileUseCase
import bo.tuki.app.feature.movements.ui.MovementsRoute
import bo.tuki.app.feature.movements.ui.NewMovementRoute
import bo.tuki.app.feature.movements.ui.RegisterMovementSheet
import org.koin.compose.koinInject

// Estructura principal: decide entre bienvenida e Inicio según la sesión, y muestra la
// barra inferior en las cuatro pestañas principales.
@Composable
fun TukiApp(
    navController: NavHostController = rememberNavController(),
    sessionManager: SessionManager = koinInject(),
    syncCoordinator: SyncCoordinator = koinInject(),
    getProfile: GetProfileUseCase = koinInject(),
) {
    val isAuthenticated by sessionManager.isAuthenticated.collectAsState()
    val isSessionExpired by sessionManager.isSessionExpired.collectAsState()
    val canAccessApp = isAuthenticated || isSessionExpired
    // Fijo al entrar para que el grafo no se reconstruya en cada cambio de sesión.
    val startDestination = remember { if (canAccessApp) HomeRoute else WelcomeRoute }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isOnAuthFlow = currentDestination?.hasRoute(WelcomeRoute::class) == true ||
        currentDestination?.hasRoute(LoginRoute::class) == true
    val currentTab = TopLevelDestination.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    }
    // En bienvenida, acceso y formularios no hay barra inferior. Antes del primer destino
    // se usa el estado de sesión para evitar parpadeos al abrir la app.
    val showBottomBar = if (currentDestination == null) canAccessApp else currentTab != null
    val snackbar = remember { SnackbarHostState() }
    val bottomBarState = remember { TukiBottomBarState() }
    var showRegisterSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            syncCoordinator.pullSnapshotAsync()
            // Lo deja guardado para el saludo de Inicio, sin esperar a que se abra Más.
            getProfile()
        }
    }

    LaunchedEffect(isAuthenticated, isSessionExpired, currentDestination) {
        if (currentDestination == null) return@LaunchedEffect
        if (isAuthenticated && isOnAuthFlow) {
            navController.navigate(HomeRoute) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        } else if (!canAccessApp && !isOnAuthFlow) {
            showRegisterSheet = false
            navController.navigate(WelcomeRoute) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
            // Las pilas guardadas de las pestañas conservan los ViewModels de esta cuenta:
            // se descartan para que la siguiente sesión no los recupere.
            TopLevelDestination.entries.forEach { navController.clearBackStack(it.route::class) }
        }
    }

    Scaffold(
        containerColor = TukiTheme.colors.background,
        contentColor = TukiTheme.colors.text,
        // La barra ya respeta la barra de gestos del sistema; aquí solo los bordes de arriba
        // y los lados.
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        bottomBar = {
            if (showBottomBar) {
                TukiBottomBar(isFloating = bottomBarState.isFloating) {
                    TopLevelDestination.entries.forEach { destination ->
                        TukiBottomBarItem(
                            selected = destination == currentTab,
                            onClick = { navController.navigateToTab(destination) },
                            icon = painterResource(destination.icon),
                            label = stringResource(destination.label),
                            description = stringResource(destination.title),
                        )
                    }
                }
            }
        },
        snackbarHost = {
            SnackbarHost(snackbar) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = TukiShapes.tile,
                    containerColor = TukiTheme.colors.highlight,
                    contentColor = TukiTheme.colors.textOnHighlight,
                    actionColor = TukiTheme.colors.income,
                )
            }
        },
        floatingActionButton = {
            if (currentTab?.showsAddButton == true) {
                TukiAddButton(
                    onClick = { showRegisterSheet = true },
                    contentDescription = stringResource(R.string.action_register_movement),
                )
            }
        },
    ) { innerPadding ->
        val direction = LocalLayoutDirection.current
        SideEffect { bottomBarState.height = innerPadding.calculateBottomPadding() }
        // Abajo no se recorta: el contenido pasa por detrás de la barra.
        CompositionLocalProvider(LocalTukiBottomBarState provides bottomBarState) {
            TukiNavHost(
                navController = navController,
                startDestination = startDestination,
                snackbar = snackbar,
                modifier = Modifier.padding(
                    start = innerPadding.calculateStartPadding(direction),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(direction),
                ),
            )
        }
    }

    if (showRegisterSheet) {
        RegisterMovementSheet(
            onSelect = { type ->
                showRegisterSheet = false
                navController.navigate(NewMovementRoute(type)) { launchSingleTop = true }
            },
            onDismiss = { showRegisterSheet = false },
        )
    }
}

// Cambiar de pestaña no apila pantallas: vuelve a la pestaña guardando y recuperando el
// estado de cada una, y "atrás" desde cualquier pestaña regresa a Inicio. Se apunta a
// HomeRoute y no al destino inicial del grafo, que sin sesión es la bienvenida y ya no
// está en la pila después de entrar.
internal fun NavHostController.navigateToTab(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo<HomeRoute> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

// Movimientos filtrados por una cuenta. Se abre como pestaña pero sin recuperar lo que tenía
// antes, que sería la lista sin este filtro.
internal fun NavHostController.navigateToMovementsOf(accountId: String) {
    navigate(MovementsRoute(accountId)) {
        popUpTo<HomeRoute> { saveState = true }
        launchSingleTop = true
    }
}
