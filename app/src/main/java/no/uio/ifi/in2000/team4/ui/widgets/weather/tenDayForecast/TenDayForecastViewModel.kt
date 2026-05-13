package no.uio.ifi.in2000.team4.ui.widgets.weather.tenDayForecast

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
import no.uio.ifi.in2000.team4.data.weather.useCase.DailyForecast
import no.uio.ifi.in2000.team4.data.weather.useCase.GetTenDayForecastUseCase
import javax.inject.Inject

data class TenDayForecastUiState(
    val days: List<DailyForecast> = emptyList(),
    val currentTemp: Int? = null,
    val forecast: QueryState<Forecast> = QueryState.Loading,
)

@HiltViewModel
class TenDayForecastViewModel @Inject constructor(
    private val forecastRepository: ForecastRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val getTenDayForecast: GetTenDayForecastUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TenDayForecastUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                forecastRepository.forecastFlow,
                preferencesRepository.preferencesFlow,
            ) { state, prefs -> state to prefs }.collect { (state, prefs) ->
                _uiState.update {
                    val data = (state as? QueryState.Success)?.data
                    if (data != null) {
                        val result = getTenDayForecast(data, prefs)
                        it.copy(
                            forecast = state,
                            days = result.days,
                            currentTemp = result.currentTemp,
                        )
                    } else {
                        it.copy(forecast = state)
                    }
                }
            }
        }
    }

}
