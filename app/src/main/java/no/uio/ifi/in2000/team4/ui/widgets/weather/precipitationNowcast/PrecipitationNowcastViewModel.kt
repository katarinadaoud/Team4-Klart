package no.uio.ifi.in2000.team4.ui.widgets.weather.precipitationNowcast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.PrecipitationPoint
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import javax.inject.Inject

data class PrecipitationNowcastUiState(
    val location: Coordinates = OSLO,
    val points: List<PrecipitationPoint> = emptyList(),
    val query: QueryState<List<PrecipitationPoint>> = QueryState.Loading,
)

@HiltViewModel
class PrecipitationNowcastViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PrecipitationNowcastUiState())
    val uiState = _uiState.asStateFlow()

    private val nowcastQuery = Query(
        function = { weatherRepository.getNowcastPrecipitation(_uiState.value.location) },
        scope = viewModelScope,
    )

    init {
        viewModelScope.launch {
            nowcastQuery.state.collect { state ->
                _uiState.update {
                    it.copy(
                        query = state,
                        points = if (state is QueryState.Success) state.data else it.points,
                    )
                }
            }
        }
    }

    fun updateLocation(location: Coordinates) {
        if (_uiState.value.location == location) return
        _uiState.update { it.copy(location = location) }
        nowcastQuery.refetch()
    }
}
