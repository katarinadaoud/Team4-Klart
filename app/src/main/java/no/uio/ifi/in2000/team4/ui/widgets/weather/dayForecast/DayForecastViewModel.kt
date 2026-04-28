package no.uio.ifi.in2000.team4.ui.widgets.weather.dayForecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.repository.NowcastRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import java.time.Instant

data class DayForecastUiState(
    val time: Instant = Instant.now(),
    val location: Coordinates = OSLO,
    val nowcast: QueryState<Nowcast?> = QueryState.Loading
)

@HiltViewModel
class DayForecastViewModel @Inject constructor(
    private val nowcastRepository: NowcastRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DayForecastUiState())
    val uiState = _uiState.asStateFlow()

    val nowcast =
        Query(
            function = { nowcastRepository.getWeather(_uiState.value.location).nowcast },
            viewModelScope
        )

    init {
        viewModelScope.launch {
            nowcast.state.collect { queryState ->
                _uiState.update { it.copy(nowcast = nowcast.state.value) }
            }
        }
    }

    fun updateLocation(location: Coordinates) {
        _uiState.update { it.copy(location = location) }
        nowcast.refetch()
    }

    fun updateReferenceTime(time: Instant) {
        _uiState.update { it.copy(time = time) }
        nowcast.refetch()
    }
}