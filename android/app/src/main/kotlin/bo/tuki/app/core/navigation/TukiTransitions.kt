package bo.tuki.app.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute

private const val ENTER_MILLIS = 250
private const val EXIT_MILLIS = 150

// La pantalla se mueve solo una décima de su ancho: basta para mostrar hacia dónde se va.
private const val SLIDE_FRACTION = 10

private typealias TransitionScope = AnimatedContentTransitionScope<NavBackStackEntry>

internal fun TransitionScope.tukiEnter(isBack: Boolean): EnterTransition {
    val direction = direction(isBack)
    return fadeIn(tween(ENTER_MILLIS)) +
        slideInHorizontally(tween(ENTER_MILLIS)) { direction * it / SLIDE_FRACTION }
}

internal fun TransitionScope.tukiExit(isBack: Boolean): ExitTransition {
    val direction = direction(isBack)
    return fadeOut(tween(EXIT_MILLIS)) +
        slideOutHorizontally(tween(EXIT_MILLIS)) { -direction * it / SLIDE_FRACTION }
}

// Entre pestañas manda su orden en la barra; en lo demás, si se avanza o se vuelve.
private fun TransitionScope.direction(isBack: Boolean): Int {
    val from = initialState.tabIndex()
    val to = targetState.tabIndex()
    return when {
        from >= 0 && to >= 0 -> if (to >= from) 1 else -1
        isBack -> -1
        else -> 1
    }
}

private fun NavBackStackEntry.tabIndex(): Int =
    TopLevelDestination.entries.indexOfFirst { destination.hasRoute(it.route::class) }
