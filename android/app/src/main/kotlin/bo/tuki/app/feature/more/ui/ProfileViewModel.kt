package bo.tuki.app.feature.more.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.auth.domain.LogoutUseCase
import bo.tuki.app.feature.more.domain.GetProfileUseCase
import bo.tuki.app.feature.more.domain.ProfileError
import bo.tuki.app.feature.more.domain.ProfileResult
import bo.tuki.app.feature.more.domain.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Estado compartido entre la tarjeta de perfil en Más y la pantalla Perfil y ajustes.
sealed interface ProfileUiState {
    data class Loading(val isSlow: Boolean = false) : ProfileUiState

    data class Success(val profile: UserProfile) : ProfileUiState

    data class Error(val error: ProfileError) : ProfileUiState
}

// Carga el perfil desde GET /api/v1/me y gestiona reintento y cierre de sesión (TK-85).
class ProfileViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
    coroutineScope: CoroutineScope? = null,
    private val slowLoadingDelayMillis: Long = DEFAULT_SLOW_LOADING_DELAY_MILLIS,
) : ViewModel() {
    private val scope: CoroutineScope = coroutineScope ?: viewModelScope
    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var slowHintJob: Job? = null

    init {
        loadProfile()
    }

    fun loadProfile() {
        loadJob?.cancel()
        slowHintJob?.cancel()
        _uiState.value = ProfileUiState.Loading(isSlow = false)

        slowHintJob = scope.launch {
            delay(slowLoadingDelayMillis)
            val current = _uiState.value
            if (current is ProfileUiState.Loading) {
                _uiState.value = ProfileUiState.Loading(isSlow = true)
            }
        }

        loadJob = scope.launch {
            val result = getProfileUseCase()
            slowHintJob?.cancel()
            _uiState.value = when (result) {
                is ProfileResult.Success -> ProfileUiState.Success(result.profile)
                is ProfileResult.Failure -> ProfileUiState.Error(result.error)
            }
        }
    }

    fun retry() {
        loadProfile()
    }

    fun logout() {
        logoutUseCase()
    }

    override fun onCleared() {
        loadJob?.cancel()
        slowHintJob?.cancel()
        super.onCleared()
    }

    private companion object {
        // Umbral provisional de docs/producto/wireframes/estados.md.
        const val DEFAULT_SLOW_LOADING_DELAY_MILLIS = 8_000L
    }
}
