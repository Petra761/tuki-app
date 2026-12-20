package bo.tuki.app.feature.more.ui

import androidx.lifecycle.ViewModel
import bo.tuki.app.feature.auth.domain.LogoutUseCase

// Maneja el cierre de sesión desde la pestaña Más.
class MoreViewModel(private val logoutUseCase: LogoutUseCase) : ViewModel() {
    fun logout() {
        logoutUseCase()
    }
}
