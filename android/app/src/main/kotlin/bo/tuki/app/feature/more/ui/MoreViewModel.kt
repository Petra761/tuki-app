package bo.tuki.app.feature.more.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.auth.domain.LogoutUseCase
import bo.tuki.app.feature.more.domain.GetProfileUseCase
import bo.tuki.app.feature.more.domain.ProfileResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Maneja la tarjeta de perfil y el cierre de sesión desde la pestaña Más.
class MoreViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
    coroutineScope: CoroutineScope? = null,
) : ViewModel() {
    private val scope: CoroutineScope = coroutineScope ?: viewModelScope
    private val _profileState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading())
    val profileState: StateFlow<ProfileUiState> = _profileState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadProfile()
    }

    fun loadProfile() {
        loadJob?.cancel()
        _profileState.value = ProfileUiState.Loading()
        loadJob = scope.launch {
            val result = getProfileUseCase()
            _profileState.value = when (result) {
                is ProfileResult.Success -> ProfileUiState.Success(result.profile)
                is ProfileResult.Failure -> ProfileUiState.Error(result.error)
            }
        }
    }

    fun retryProfile() {
        loadProfile()
    }

    fun logout() {
        logoutUseCase()
    }

    override fun onCleared() {
        loadJob?.cancel()
        super.onCleared()
    }
}
