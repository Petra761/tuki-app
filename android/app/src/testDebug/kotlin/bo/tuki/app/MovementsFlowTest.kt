package bo.tuki.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import bo.tuki.app.core.designsystem.TukiTheme
import bo.tuki.app.core.navigation.TopLevelDestination
import bo.tuki.app.core.network.SessionManager
import bo.tuki.app.core.offline.AccountEntity
import bo.tuki.app.core.offline.CategoryEntity
import bo.tuki.app.core.offline.TukiDatabase
import java.io.IOException
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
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

// Recorre la app completa sin conexión: registrar un gasto, verlo en la lista y comprobar
// el saldo de su cuenta.
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi")
class MovementsFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: NavHostController

    @After
    fun tearDown() = stopKoin()

    @Test
    fun registerExpenseAndSeeItInTheListAndTheBalance() {
        openAppWithData()
        openTab(TopLevelDestination.MOVEMENTS)
        waitForText("Sin movimientos en este mes")

        click("Registrar movimiento")
        waitForText("Gasto")
        compose.onNodeWithText("Gasto").performClick()
        waitForText("Escribe el monto")
        listOf("2", "5", "Coma decimal", "5").forEach { key ->
            if (key.length == 1) compose.onNodeWithText(key).performClick() else click(key)
        }
        waitForText("Efectivo quedará en Bs 74,50")
        compose.onNodeWithText("Guardar").performClick()
        waitForText("Elige una categoría.")
        compose.onNodeWithText("Comida").performScrollTo().performClick()
        compose.onNodeWithText("Guardar").performClick()

        waitForText("Hoy")
        waitForText("− Bs 25,50")
        waitForText("Comida")

        openTab(TopLevelDestination.ACCOUNTS)
        // Total: Bs 74,50 de Efectivo más Bs 500 de Banco.
        waitForText("Bs 574,50")
        waitForText("Bs 74,50")
    }

    @Test
    fun accountOpensItsMovementsAndTheFilterCanBeRemoved() {
        openAppWithData()
        openTab(TopLevelDestination.ACCOUNTS)
        waitForText("Banco")
        compose.onNodeWithText("Banco").performClick()

        waitForText("Balance de Banco")
        compose.onNodeWithText("Banco").performClick()
        waitForText("Balance")
        compose.waitForIdle()
        assertTrue(
            compose.onAllNodesWithText("Balance de Banco").fetchSemanticsNodes().isEmpty(),
        )
    }

    @Test
    fun closingAWrittenFormAsksBeforeDiscarding() {
        openAppWithData()
        click("Registrar movimiento")
        waitForText("Ingreso")
        compose.onNodeWithText("Ingreso").performClick()
        waitForText("Escribe el monto")
        compose.onNodeWithText("7").performClick()
        click("Cerrar sin guardar")

        waitForText("¿Descartar este movimiento?")
        compose.onNodeWithText("Descartar").performClick()
        compose.waitUntilAtLeastOneExists(
            hasContentDescription("Registrar movimiento"),
            TIMEOUT_MS,
        )
    }

    @Test
    fun editAndDeleteAMovementFromItsDetail() {
        openAppWithData()
        registerFood("40")
        openTab(TopLevelDestination.MOVEMENTS)
        waitForText("Hoy")

        compose.onNodeWithText("Comida").performClick()
        waitForText("Eliminar movimiento")
        compose.onNodeWithText("Editar").performClick()
        waitForText("Editar gasto")
        // El saldo ya tenía descontados los Bs 40.
        waitForText("Efectivo quedará en Bs 60,00")
        click("Borrar")
        waitForText("Efectivo quedará en Bs 96,00")

        // Cerrar con cambios pregunta; seguir editando no pierde lo escrito.
        click("Cerrar sin guardar")
        waitForText("¿Descartar los cambios?")
        compose.onNodeWithText("Seguir editando").performClick()
        compose.onNodeWithText("Transporte").performScrollTo().performClick()
        compose.onNodeWithText("Guardar").performClick()

        waitForText("Eliminar movimiento")
        waitForText("Transporte")
        waitForText("− Bs 4,00")
        compose.onNodeWithText("Eliminar movimiento").performClick()
        waitForText("¿Eliminar este movimiento?")
        compose.onNodeWithText("Eliminar").performClick()

        waitForText("Sin movimientos en este mes")
        openTab(TopLevelDestination.ACCOUNTS)
        waitForText("Bs 600,00")
    }

    @Test
    fun homeOpensTheDetailAndAnUnchangedEditClosesWithoutAsking() {
        openAppWithData()
        registerFood("40")
        waitForText("Últimos movimientos")
        // El nombre también sale en la distribución de gastos, que no se puede tocar.
        val row = hasText("Comida") and hasClickAction()
        compose.waitUntilAtLeastOneExists(row, TIMEOUT_MS)
        compose.onNode(row).performScrollTo().performClick()
        waitForText("Eliminar movimiento")
        compose.onNodeWithText("Editar").performClick()
        waitForText("Editar gasto")
        waitForText("Efectivo quedará en Bs 60,00")

        click("Cerrar sin guardar")
        waitForText("Eliminar movimiento")
        click("Volver")
        waitForText("Últimos movimientos")
    }

    @Test
    fun calendarSearchAndFiltersFindTheSameMovement() {
        openAppWithData()
        registerFood("40")
        openTab(TopLevelDestination.MOVEMENTS)
        waitForText("− Bs 40,00")

        click("Vista de calendario")
        compose.waitUntilAtLeastOneExists(
            hasContentDescription("Hoy, con gastos") and isSelected(),
            TIMEOUT_MS,
        )
        waitForText("Comida")

        click("Filtrar")
        waitForText("Categorías de gasto")
        compose.onNodeWithText("Transporte").performScrollTo().performClick()
        compose.onNodeWithText("Listo").performClick()
        waitForText("Balance de Transporte")
        waitForText("Nada que mostrar con este filtro.")
        compose.onNodeWithText("Transporte").performClick()
        waitForText("Comida")

        click("Buscar")
        compose.onNodeWithContentDescription("Buscar por nota o categoría")
            .performTextInput("cómi")
        waitForText("− Bs 40,00")
        compose.onNode(hasText("Comida") and hasClickAction()).performClick()
        waitForText("Eliminar movimiento")
        click("Volver")
        click("Borrar la búsqueda")
        waitForText("Busca en todos tus meses por nota o categoría.")
        click("Cerrar el buscador")
        compose.waitUntilAtLeastOneExists(hasContentDescription("Buscar"), TIMEOUT_MS)
    }

    private fun registerFood(digits: String) {
        click("Registrar movimiento")
        waitForText("Gasto")
        compose.onNodeWithText("Gasto").performClick()
        waitForText("Comida")
        digits.forEach { compose.onNodeWithText(it.toString()).performClick() }
        compose.onNodeWithText("Comida").performScrollTo().performClick()
        compose.onNodeWithText("Guardar").performClick()
        compose.waitUntilAtLeastOneExists(
            hasContentDescription("Registrar movimiento"),
            TIMEOUT_MS,
        )
    }

    private fun openAppWithData() {
        loadKoinModules(
            module {
                single {
                    OkHttpClient.Builder()
                        .addInterceptor { throw IOException("sin red en la prueba") }
                        .build()
                }
            },
        )
        KoinPlatform.getKoin().get<SessionManager>().onSessionStarted("token", Long.MAX_VALUE)
        val database = KoinPlatform.getKoin().get<TukiDatabase>()
        runBlocking {
            database.accountDao().upsertAll(
                listOf(
                    AccountEntity("a1", "Efectivo", "cash", 10_000L, true, false, "2026-12-01"),
                    AccountEntity("a2", "Banco", "card", 50_000L, true, false, "2026-12-02"),
                ),
            )
            database.categoryDao().upsertAll(
                listOf(
                    CategoryEntity("c1", "Comida", "expense", "soup", 0),
                    CategoryEntity("c2", "Transporte", "expense", "bus", 0),
                    CategoryEntity("c3", "Sueldo", "income", "cash", 0),
                ),
            )
        }
        compose.setContent {
            navController = rememberNavController()
            TukiTheme { TukiApp(navController = navController) }
        }
        compose.waitForIdle()
    }

    private fun openTab(tab: TopLevelDestination) {
        compose.runOnIdle { navController.navigateToTab(tab) }
        compose.waitForIdle()
    }

    private fun click(description: String) {
        compose.onNodeWithContentDescription(description).performClick()
    }

    private fun waitForText(text: String) =
        compose.waitUntilAtLeastOneExists(hasText(text), TIMEOUT_MS)

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}
