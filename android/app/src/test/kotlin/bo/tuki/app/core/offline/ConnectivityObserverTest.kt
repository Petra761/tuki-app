package bo.tuki.app.core.offline

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ConnectivityObserverTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val manager = context.getSystemService(ConnectivityManager::class.java)
    private val internet = ShadowNetworkCapabilities.newInstance().also {
        shadowOf(it).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // Al activar el modo avión, Android avisa que la red se cayó unos milisegundos antes de
    // dejar de darla como activa.
    @Test
    fun `se entera de que no hay red aunque el sistema todavia la de como activa`() {
        val wifi = checkNotNull(manager.activeNetwork)
        shadowOf(manager).setNetworkCapabilities(wifi, internet)
        val observer = AndroidConnectivityObserver(context)
        val callback = shadowOf(manager).networkCallbacks.single()
        assertTrue(observer.isOnline.value)

        callback.onLost(wifi)
        assertFalse(observer.isOnline.value)

        callback.onAvailable(wifi)
        assertTrue(observer.isOnline.value)
    }
}
