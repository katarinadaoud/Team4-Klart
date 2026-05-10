package no.uio.ifi.in2000.team4.ui.widgets.weather.precipitationNowcast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.model.PrecipitationPoint
import no.uio.ifi.in2000.team4.data.weather.repository.ForecastRepository
import javax.inject.Inject

data class PrecipitationNowcastUiState(
    val points: List<PrecipitationPoint> = emptyList(),
    val query: QueryState<Nowcast> = QueryState.Loading,
)

@HiltViewModel
class PrecipitationNowcastViewModel @Inject constructor(
    private val forecastRepository: ForecastRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PrecipitationNowcastUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            forecastRepository.nowcastFlow.collect { state ->
                _uiState.update {
                    it.copy(
                        query = state,
                        points = if (state is QueryState.Success) {
                            state.data.precipitationNext90Minutes.map { p ->
                                PrecipitationPoint(
                                    time = p.time,
                                    rate = p.measurement.amount ?: 0.0,
                                )
                            }
                        } else {
                            it.points
                        },
                    )
                }
            }
        }
    }

}
