package bo.tuki.app.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.home.domain.Dashboard
import bo.tuki.app.feature.home.domain.HomeRepository
import bo.tuki.app.feature.movements.domain.todayInBolivia
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface HomeState {
    data object Loading : HomeState

    data class Failed(val offline: Boolean) : HomeState

    data class Ready(val dashboard: Dashboard, val today: LocalDate) : HomeState
}

class HomeViewModel(
    private val repository: HomeRepository,
    private val today: () -> LocalDate = ::todayInBolivia,
) : ViewModel() {
    private val state = MutableStateFlow<HomeState>(HomeState.Loading)
    val uiState = state.asStateFlow()
    private var request: Job? = null
    private var month: YearMonth? = null

    // Se llama al volver a la pantalla. Los datos se actualizan solos: solo hay que empezar de
    // nuevo si falló o si cambió el mes.
    fun refresh() {
        val current = YearMonth.from(today())
        if (request?.isActive == true && month == current) return
        request?.cancel()
        month = current
        if (state.value !is HomeState.Ready) state.value = HomeState.Loading
        request = viewModelScope.launch {
            repository.observe(current)
                .catch { error -> state.value = HomeState.Failed(error is IOException) }
                .collect { state.value = HomeState.Ready(it, today()) }
        }
    }
}
