package bo.tuki.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import bo.tuki.app.core.designsystem.TukiBottomBar
import bo.tuki.app.core.designsystem.TukiBottomBarItem
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.navigation.TopLevelDestination
import bo.tuki.app.core.navigation.TukiNavHost

// Estructura principal: la barra inferior con las cuatro pestañas y, encima, la
// pantalla del destino actual.
@Composable
fun TukiApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        containerColor = TukiTheme.colors.background,
        contentColor = TukiTheme.colors.text,
        // La barra ya respeta la barra de gestos del sistema; aquí solo los bordes de arriba
        // y los lados.
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        bottomBar = {
            TukiBottomBar {
                TopLevelDestination.entries.forEach { destination ->
                    val selected = currentDestination?.hierarchy
                        ?.any { it.hasRoute(destination.route::class) } == true
                    TukiBottomBarItem(
                        selected = selected,
                        onClick = { navController.navigateToTab(destination) },
                        icon = painterResource(destination.icon),
                        label = stringResource(destination.label),
                        description = stringResource(destination.title),
                    )
                }
            }
        },
    ) { innerPadding ->
        TukiNavHost(navController = navController, modifier = Modifier.padding(innerPadding))
    }
}

// Cambiar de pestaña no apila pantallas: vuelve a la pestaña guardando y recuperando el
// estado de cada una, y "atrás" desde cualquier pestaña regresa a Inicio.
private fun NavHostController.navigateToTab(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
