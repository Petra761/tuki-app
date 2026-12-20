package bo.tuki.app.core.network

import bo.tuki.app.feature.auth.domain.SessionStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {
    @Test
    fun `arranca no autenticado cuando no hay token guardado`() {
        val storage = InMemorySessionStorage()
        val manager = SessionManager(storage, clock = { 1_000L })

        assertFalse(manager.isAuthenticated.value)
        assertNull(manager.currentToken())
    }

    @Test
    fun `guarda la sesion y marca autenticado`() {
        val storage = InMemorySessionStorage()
        val manager = SessionManager(storage, clock = { 1_000L })

        manager.onSessionStarted("jwt-abc", expiresAtMillis = 5_000L)

        assertTrue(manager.isAuthenticated.value)
        assertEquals("jwt-abc", manager.currentToken())
    }

    @Test
    fun `clearSession borra el token y desautentica`() {
        val storage = InMemorySessionStorage()
        val manager = SessionManager(storage, clock = { 1_000L })
        manager.onSessionStarted("jwt-abc", expiresAtMillis = 5_000L)

        manager.clearSession()

        assertFalse(manager.isAuthenticated.value)
        assertNull(manager.currentToken())
    }

    @Test
    fun `currentToken desautentica cuando el token expira`() {
        var now = 1_000L
        val storage = InMemorySessionStorage()
        val manager = SessionManager(storage, clock = { now })
        manager.onSessionStarted("jwt-abc", expiresAtMillis = 2_000L)

        now = 2_000L

        assertNull(manager.currentToken())
        assertFalse(manager.isAuthenticated.value)
    }

    private class InMemorySessionStorage : SessionStorage {
        private var token: String? = null
        private var expiresAtMillis: Long = 0L

        override fun saveToken(accessToken: String, expiresAtMillis: Long) {
            token = accessToken
            this.expiresAtMillis = expiresAtMillis
        }

        override fun getValidToken(nowMillis: Long): String? {
            if (token == null || expiresAtMillis <= nowMillis) {
                clear()
                return null
            }
            return token
        }

        override fun clear() {
            token = null
            expiresAtMillis = 0L
        }
    }
}
