package no.uio.ifi.in2000.team4.ui.widgets.weather.hourlyForecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.SunEvent
import no.uio.ifi.in2000.team4.data.weather.repository.SunpositionRepository
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/**
 * One cell in the horizontal hourly strip. Sealed so renderers can `when` over
 * the three kinds and the compiler keeps them honest.
 */
sealed interface HourlyItem {
    data class Weather(
        val label: String,
        val temperature: Int,
        val weatherSymbol: WeatherSymbolCode?,
    ) : HourlyItem

    data class Sunrise(val time: String) : HourlyItem
    data class Sunset(val time: String) : HourlyItem
}

data class HourlyForecastUiState(
    val location: Coordinates = OSLO,
    val items: List<HourlyItem> = emptyList(),
    val forecast: QueryState<List<WeatherDataPoint>> = QueryState.Loading,
    val sunEvents: QueryState<List<SunEvent>> = QueryState.Loading,
)

@HiltViewModel
class HourlyForecastViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val sunpositionRepository: SunpositionRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HourlyForecastUiState())
    val uiState = _uiState.asStateFlow()

    private val forecastQuery = Query(
        function = { weatherRepository.getLocationForecast(_uiState.value.location) },
        scope = viewModelScope,
    )

    private val sunEventsQuery = Query(
        function = {
            sunpositionRepository.getSunEventsFor24Hours(_uiState.value.location, Instant.now())
        },
        scope = viewModelScope,
    )

    init {
        // Combine forecast + sunEvents into a single update so we never
        // rebuild items from a half-updated state (which previously could
        // happen with two parallel collectors each calling rebuildItems()).
        viewModelScope.launch {
            combine(
                forecastQuery.state,
                sunEventsQuery.state,
            ) { forecast, sunEvents -> forecast to sunEvents }
                .collect { (forecast, sunEvents) ->
                    val items = rebuildItems(forecast, sunEvents)
                    _uiState.update {
                        it.copy(
                            forecast = forecast,
                            sunEvents = sunEvents,
                            items = items ?: it.items,
                        )
                    }
                }
        }
    }

    fun updateLocation(location: Coordinates) {
        if (_uiState.value.location == location) return
        _uiState.update { it.copy(location = location) }
        forecastQuery.refetch()
        sunEventsQuery.refetch()
    }

    private fun rebuildItems(
        forecastState: QueryState<List<WeatherDataPoint>>,
        sunEventsState: QueryState<List<SunEvent>>,
    ): List<HourlyItem>? {
        val forecast = (forecastState as? QueryState.Success)?.data ?: return null
        val sunEvents = (sunEventsState as? QueryState.Success)?.data ?: emptyList()

        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val next24h = forecast.filter {
            val instant = Instant.parse(it.time)
            instant.isAfter(now.minusSeconds(3600)) &&
                instant.isBefore(now.plusSeconds(24 * 3600))
        }
        return buildHourlyItems(next24h, zone, sunEvents)
    }
}

internal fun buildHourlyItems(
    hourlyData: List<WeatherDataPoint>,
    zone: ZoneId,
    sunEvents: List<SunEvent>,
): List<HourlyItem> {
    val items = mutableListOf<HourlyItem>()
    val sortedEvents = sunEvents.sortedBy { it.time }
    var sunEventIndex = 0

    fun emitSunEvent(event: SunEvent) {
        val zoned = event.time.atZone(zone)
        val label = "%d:%02d".format(zoned.hour, zoned.minute)
        items += when (event) {
            is SunEvent.Sunrise -> HourlyItem.Sunrise(label)
            is SunEvent.Sunset -> HourlyItem.Sunset(label)
        }
    }

    hourlyData.forEachIndexed { index, dataPoint ->
        val zoned = Instant.parse(dataPoint.time).atZone(zone)
        val label = if (index == 0) "now" else "%d".format(zoned.hour)

        while (sunEventIndex < sortedEvents.size &&
            sortedEvents[sunEventIndex].time.isBefore(zoned.toInstant())
        ) {
            emitSunEvent(sortedEvents[sunEventIndex])
            sunEventIndex++
        }

        items += HourlyItem.Weather(
            label = label,
            temperature = dataPoint.temperature.toInt(),
            weatherSymbol = dataPoint.weatherSymbol,
        )
    }

    while (sunEventIndex < sortedEvents.size) {
        emitSunEvent(sortedEvents[sunEventIndex])
        sunEventIndex++
    }

    return items
}
