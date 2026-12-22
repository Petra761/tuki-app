package bo.tuki.app.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.home.domain.Dashboard
import bo.tuki.app.feature.home.domain.HomeRepository
import java.time.YearMonth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeState {
    data object Loading : HomeState

    data class Failed(val offline: Boolean) : HomeState

    data class Ready(val dashboard: Dashboard) : HomeState
}

class HomeViewModel(private val repository: HomeRepository) : ViewModel() {
    private val state = MutableStateFlow<HomeState>(HomeState.Loading)
    val uiState = state.asStateFlow()
    private var request: Job? = null

    fun refresh() {
        if (request?.isActive == true) return
        if (state.value !is HomeState.Ready) state.value = HomeState.Loading
        request = viewModelScope.launch {
            state.value = try {
                HomeState.Ready(repository.load(YearMonth.now()))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                HomeState.Failed(error is java.io.IOException)
            }
        }
    }
}
