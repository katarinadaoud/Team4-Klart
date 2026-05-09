package no.uio.ifi.in2000.team4.ui.widgets.weather.tenDayForecast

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
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class DailyForecast(
    val date: LocalDate,
    val highTemp: Int,
    val lowTemp: Int,
    val weatherSymbol: WeatherSymbolCode?,
    val windSpeed: Double?,
    val precipitation: Boolean,
)

data class TenDayForecastUiState(
    val location: Coordinates = OSLO,
    val days: List<DailyForecast> = emptyList(),
    /** Current temperature, used to render the today-marker on the bar. */
    val currentTemp: Int? = null,
    val forecast: QueryState<List<WeatherDataPoint>> = QueryState.Loading,
)

@HiltViewModel
class TenDayForecastViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TenDayForecastUiState())
    val uiState = _uiState.asStateFlow()

    private val forecastQuery = Query(
        function = { weatherRepository.getLocationForecast(_uiState.value.location) },
        scope = viewModelScope,
    )

    init {
        viewModelScope.launch {
            forecastQuery.state.collect { state ->
                _uiState.update {
                    val data = (state as? QueryState.Success)?.data
                    it.copy(
                        forecast = state,
                        days = if (data != null) buildDailyForecast(data) else it.days,
                        currentTemp = data?.firstOrNull()?.temperature?.toInt() ?: it.currentTemp,
                    )
                }
            }
        }
    }

    fun updateLocation(location: Coordinates) {
        if (_uiState.value.location == location) return
        _uiState.update { it.copy(location = location) }
        forecastQuery.refetch()
    }
}

internal fun buildDailyForecast(forecast: List<WeatherDataPoint>): List<DailyForecast> {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)

    return forecast
        .groupBy { Instant.parse(it.time).atZone(zone).toLocalDate() }
        .filter { it.key >= today }
        .toSortedMap()
        .map { (date, points) ->
            val midday = points.minByOrNull {
                val hour = Instant.parse(it.time).atZone(zone).hour
                kotlin.math.abs(hour - 12)
            }
            DailyForecast(
                date = date,
                highTemp = points.maxOf { it.temperature }.toInt(),
                lowTemp = points.minOf { it.temperature }.toInt(),
                weatherSymbol = midday?.weatherSymbol,
                windSpeed = midday?.windSpeed,
                precipitation = points.any { point ->
                    point.weatherSymbol?.name?.let { name ->
                        name.contains("RAIN", true) ||
                            name.contains("SLEET", true) ||
                            name.contains("SNOW", true)
                    } == true
                },
            )
        }
}
