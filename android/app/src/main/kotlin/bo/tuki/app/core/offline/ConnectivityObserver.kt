package bo.tuki.app.core.offline

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Observa si el dispositivo tiene conexión a internet activa.
interface ConnectivityObserver {
    val isOnline: StateFlow<Boolean>
}

class AndroidConnectivityObserver(context: Context) : ConnectivityObserver {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val _isOnline = MutableStateFlow(checkCurrentConnection())
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    init {
        try {
            // Solo la red principal: si cambia de Wi-Fi a datos llega `onAvailable` con la nueva,
            // y `onLost` significa que no quedó ninguna.
            connectivityManager?.registerDefaultNetworkCallback(
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        _isOnline.value = true
                    }

                    // No se consulta `activeNetwork`: al activar el modo avión, Android la sigue
                    // dando por activa unos milisegundos después de este aviso.
                    override fun onLost(network: Network) {
                        _isOnline.value = false
                    }

                    override fun onCapabilitiesChanged(
                        network: Network,
                        networkCapabilities: NetworkCapabilities,
                    ) {
                        _isOnline.value = networkCapabilities.hasCapability(
                            NetworkCapabilities.NET_CAPABILITY_INTERNET,
                        )
                    }
                },
            )
        } catch (_: SecurityException) {
            // Sin permiso o en entorno de pruebas: conserva el estado inicial.
        } catch (_: RuntimeException) {
            // Algunos entornos de pruebas no soportan callbacks de red.
        }
    }

    private fun checkCurrentConnection(): Boolean {
        val manager = connectivityManager ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
