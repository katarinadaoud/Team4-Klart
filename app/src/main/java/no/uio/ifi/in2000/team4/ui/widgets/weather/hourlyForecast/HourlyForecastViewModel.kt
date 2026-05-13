package no.uio.ifi.in2000.team4.ui.widgets.weather.hourlyForecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.data.preferences.UserPreferencesRepository
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.repository.ForecastRepository
import no.uio.ifi.in2000.team4.data.weather.repository.SunEvent
import no.uio.ifi.in2000.team4.data.weather.useCase.GetHourlyForecastUseCase
import no.uio.ifi.in2000.team4.data.weather.useCase.HourlyItem
import javax.inject.Inject

data class HourlyForecastUiState(
    val items: List<HourlyItem> = emptyList(),
    val forecast: QueryState<Forecast> = QueryState.Loading,
    val sunEvents: QueryState<List<SunEvent>> = QueryState.Loading,
)

@HiltViewModel
class HourlyForecastViewModel @Inject constructor(
    private val forecastRepository: ForecastRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val getHourlyForecast: GetHourlyForecastUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HourlyForecastUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                forecastRepository.forecastFlow,
                forecastRepository.sunriseFlow,
                preferencesRepository.preferencesFlow,
            ) { forecast, sunEvents, prefs -> Triple(forecast, sunEvents, prefs) }
                .collect { (forecastState, sunEventsState, prefs) ->
                    val forecast = (forecastState as? QueryState.Success)?.data
                    val sunEvents = (sunEventsState as? QueryState.Success)?.data
                    val items = if (forecast != null) {
                        getHourlyForecast(forecast, sunEvents ?: emptyList(), prefs)
                    } else null

                    _uiState.update {
                        it.copy(
                            forecast = forecastState,
                            sunEvents = sunEventsState,
                            items = items ?: it.items,
                        )
                    }
                }
        }
    }

}
