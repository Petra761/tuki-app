package bo.tuki.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.navigation.TopLevelDestination
import bo.tuki.app.core.network.SessionManager
import bo.tuki.app.feature.home.ui.HomeRoute
import bo.tuki.app.feature.more.ui.MoreRoute
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.loadKoinModules
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Compone la app completa: cubre la pila de pantallas al entrar, salir y cambiar de cuenta.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SessionNavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: NavHostController

    // Nombre que devuelve GET /me: identifica a la cuenta con la sesión abierta.
    @Volatile
    private var accountName = "Ana"

    @After
    fun tearDown() = stopKoin()

    @Test
    fun backFromAnyTabReturnsHomeAfterSigningIn() {
        openApp()
        signIn()

        TopLevelDestination.entries.drop(1).forEach { tab ->
            openTab(TopLevelDestination.MOVEMENTS)
            openTab(tab)
            pressBack()
            assertOn(HomeRoute::class)
        }

        compose.runOnIdle {
            assertTrue("Quedaron pantallas apiladas", navController.previousBackStackEntry == null)
        }
    }

    @Test
    fun nextAccountNeverSeesThePreviousProfileWhenOpenedSignedIn() {
        session().onSessionStarted("token-ana", Long.MAX_VALUE)
        openApp()
        assertNextAccountSeesOnlyItsProfile()
    }

    @Test
    fun nextAccountNeverSeesThePreviousProfileAfterSigningIn() {
        openApp()
        signIn()
        assertNextAccountSeesOnlyItsProfile()
    }

    private fun assertNextAccountSeesOnlyItsProfile() {
        openTab(TopLevelDestination.MORE)
        waitForText("Ana")
        // Salir de "Más" guarda su pila; el cierre de sesión llega estando en otra pestaña.
        openTab(TopLevelDestination.MOVEMENTS)
        compose.runOnIdle { session().clearSession() }
        compose.waitForIdle()

        accountName = "Beto"
        signIn()
        openTab(TopLevelDestination.MORE)

        assertOn(MoreRoute::class)
        waitForText("Beto")
        assertTrue(
            compose.onAllNodesWithText("Ana", substring = true).fetchSemanticsNodes().isEmpty(),
        )
    }

    private fun openApp() {
        loadKoinModules(module { single { fakeClient() } })
        compose.setContent {
            navController = rememberNavController()
            TukiTheme { TukiApp(navController = navController) }
        }
    }

    private fun fakeClient() = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
            if (!request.url.encodedPath.endsWith("/me")) throw IOException("sin red en la prueba")
            val body = """{"id":"1","email":"a@b.c","name":"$accountName","plan":"free"}"""
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(body.toResponseBody("application/json".toMediaType()))
                .build()
        }
        .build()

    private fun session(): SessionManager = KoinPlatform.getKoin().get()

    private fun signIn() {
        compose.runOnIdle { session().onSessionStarted("token", Long.MAX_VALUE) }
        compose.waitForIdle()
        assertOn(HomeRoute::class)
    }

    private fun openTab(tab: TopLevelDestination) {
        compose.runOnIdle { navController.navigateToTab(tab) }
        compose.waitForIdle()
    }

    private fun pressBack() {
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    private fun assertOn(route: kotlin.reflect.KClass<*>) {
        compose.runOnIdle {
            val destination = navController.currentDestination
            assertTrue("Destino: ${destination?.route}", destination?.hasRoute(route) == true)
        }
    }

    private fun waitForText(text: String) {
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
