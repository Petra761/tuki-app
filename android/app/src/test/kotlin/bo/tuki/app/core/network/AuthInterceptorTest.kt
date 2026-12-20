package bo.tuki.app.core.network

import bo.tuki.app.feature.auth.domain.SessionStorage
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthInterceptorTest {
    @Test
    fun `agrega cabecera Bearer en rutas protegidas`() {
        val manager = authenticatedManager("jwt-secreto")
        var sentHeader: String? = null
        val client = buildClient(manager) { chain ->
            sentHeader = chain.request().header("Authorization")
            okResponse(chain.request(), 200)
        }

        client.newCall(Request.Builder().url("http://localhost/api/v1/accounts").build())
            .execute()
            .close()

        assertEquals("Bearer jwt-secreto", sentHeader)
    }

    @Test
    fun `no agrega cabecera Bearer en auth ni en health`() {
        val manager = authenticatedManager("jwt-secreto")
        val headers = mutableListOf<String?>()
        val client = buildClient(manager) { chain ->
            headers.add(chain.request().header("Authorization"))
            okResponse(chain.request(), 200)
        }

        client.newCall(Request.Builder().url("http://localhost/api/v1/auth/login").build())
            .execute()
            .close()
        client.newCall(Request.Builder().url("http://localhost/api/v1/health").build())
            .execute()
            .close()

        assertEquals(2, headers.size)
        assertNull(headers[0])
        assertNull(headers[1])
    }

    @Test
    fun `limpia la sesion cuando una ruta protegida responde 401`() {
        val manager = authenticatedManager("jwt-vencido")
        val client = buildClient(manager) { chain -> okResponse(chain.request(), 401) }

        client.newCall(Request.Builder().url("http://localhost/api/v1/accounts").build())
            .execute()
            .close()

        assertFalse(manager.isAuthenticated.value)
        assertNull(manager.currentToken())
    }

    @Test
    fun `no limpia la sesion cuando auth login responde 401`() {
        val manager = authenticatedManager("jwt-actual")
        val client = buildClient(manager) { chain -> okResponse(chain.request(), 401) }

        client.newCall(Request.Builder().url("http://localhost/api/v1/auth/login").build())
            .execute()
            .close()

        assertTrue(manager.isAuthenticated.value)
        assertEquals("jwt-actual", manager.currentToken())
    }

    private fun authenticatedManager(token: String): SessionManager {
        val manager = SessionManager(InMemorySessionStorage(), clock = { 1_000L })
        manager.onSessionStarted(token, expiresAtMillis = 60_000L)
        return manager
    }

    private fun buildClient(
        manager: SessionManager,
        terminal: (Interceptor.Chain) -> Response,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(manager))
        .addInterceptor(Interceptor(terminal))
        .build()

    private fun okResponse(request: Request, code: Int): Response = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message(if (code == 200) "OK" else "Unauthorized")
        .body("{}".toResponseBody("application/json".toMediaType()))
        .build()

    private class InMemorySessionStorage : SessionStorage {
        private var token: String? = null
        private var expiresAtMillis: Long = 0L

        override fun saveToken(accessToken: String, expiresAtMillis: Long) {
            token = accessToken
            this.expiresAtMillis = expiresAtMillis
        }

        override fun getValidToken(nowMillis: Long): String? =
            if (token != null && expiresAtMillis > nowMillis) token else null

        override fun clear() {
            token = null
            expiresAtMillis = 0L
        }
    }
}
