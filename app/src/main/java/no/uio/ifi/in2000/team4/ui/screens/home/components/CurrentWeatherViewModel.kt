package no.uio.ifi.in2000.team4.ui.screens.home.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.ForecastRepository
import no.uio.ifi.in2000.team4.ui.theme.WeatherTheme
import no.uio.ifi.in2000.team4.ui.theme.WeatherThemeController
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class CurrentWeatherUiState(
    val currentTemp: Int? = null,
    val weatherSymbol: WeatherSymbolCode? = null,
    val highTemp: Int? = null,
    val lowTemp: Int? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class CurrentWeatherViewModel @Inject constructor(
    private val forecastRepository: ForecastRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CurrentWeatherUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                forecastRepository.nowcastFlow,
                forecastRepository.forecastFlow,
            ) { nowcast, forecast -> nowcast to forecast }
                .collect { (nowcastState, forecastState) ->
                    val nowcast = (nowcastState as? QueryState.Success)?.data
                    val forecast = (forecastState as? QueryState.Success)?.data
                    val symbol = nowcast?.nextHour?.weatherSymbol
                        ?: forecast?.timeStep?.first()?.next1Hour?.symbolCode
                    WeatherThemeController.current = themeFor(symbol)

                    val zone = ZoneId.systemDefault()
                    val today = LocalDate.now(zone)
                    val todayPoints = forecast?.timeStep?.filter {
                        it.time?.atZone(zone)?.toLocalDate() == today
                    }

                    _uiState.update {
                        it.copy(
                            currentTemp = nowcast?.currentCondition?.airTemperature?.amount?.toInt() ?:
                                            forecast?.timeStep?.first()?.instant?.airTemperature?.amount?.toInt(),
                            weatherSymbol = symbol,
                            highTemp = todayPoints?.maxOfOrNull { step ->
                                step.instant.airTemperature.amount ?: Double.MIN_VALUE
                            }?.toInt(),
                            lowTemp = todayPoints?.minOfOrNull { step ->
                                step.instant.airTemperature.amount ?: Double.MAX_VALUE
                            }?.toInt(),
                            isLoading = nowcastState is QueryState.Loading && forecastState is QueryState.Loading,
                        )
                    }
                }
        }
    }
}

// TODO: Sunrise/sunset
private fun themeFor(symbol: WeatherSymbolCode?): WeatherTheme {
    if (symbol == null) return WeatherTheme.Night
    val name = symbol.name

    val isNight = name.endsWith("_NIGHT")
    val isPrecip = listOf("RAIN", "SLEET", "SNOW", "THUNDER", "SHOWERS").any { it in name }
    val isOvercast = name == "CLOUDY" || name == "FOG" || name.startsWith("PARTLYCLOUDY")

    return when {
        isPrecip -> WeatherTheme.Precipitation
        isNight -> WeatherTheme.Night
        isOvercast -> WeatherTheme.Overcast
        else -> WeatherTheme.Clear
    }
}
