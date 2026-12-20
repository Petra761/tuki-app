package bo.tuki.app.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LogoutUseCaseTest {
    @Test
    fun `invoca clearSession al cerrar sesion`() {
        var calls = 0
        val clearer = object : SessionClearer {
            override fun clearSession() {
                calls += 1
            }
        }

        LogoutUseCase(clearer)()

        assertEquals(1, calls)
    }
}
