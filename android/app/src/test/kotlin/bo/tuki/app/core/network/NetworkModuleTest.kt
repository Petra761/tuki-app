package bo.tuki.app.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import org.koin.dsl.koinApplication
import retrofit2.Retrofit

class NetworkModuleTest {
    // Koin propio de cada test: no toca el global que arranca TukiApplication.
    private val koin = koinApplication { modules(networkModule) }.koin

    @Test
    fun `el cliente apunta a la ruta base del contrato`() {
        val baseUrl = koin.get<Retrofit>().baseUrl()

        assertEquals("/api/v1/", baseUrl.encodedPath)
    }

    @Test
    fun `un campo nuevo del backend no rompe la lectura`() {
        val json = """{"totalBalanceCents":448625,"campoNuevo":true}"""

        val balance = koin.get<Json>().decodeFromString<Balance>(json)

        assertEquals(448_625L, balance.totalBalanceCents)
    }

    @Serializable
    private data class Balance(val totalBalanceCents: Long)
}
