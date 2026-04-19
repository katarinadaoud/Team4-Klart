package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.SunMovement
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.repository.SunpositionRepository
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import org.maplibre.android.geometry.LatLng
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime

data class DayForecastUiState(
    val referenceTime: Instant = Instant.now(),
    val location: LatLng = LatLng(0.0, 0.0)
)

sealed interface TimelineItem {
    val time: Instant

    data class Weather(
        override val time: Instant,
        val data: WeatherDataPoint,
        val isNow: Boolean = false
    ) : TimelineItem

    data class Sunrise(override val time: Instant) : TimelineItem
    data class Sunset(override val time: Instant) : TimelineItem
}

class DayForecastWidgetViewModel : ViewModel() {
    private val weatherRepository = WeatherRepository()
    private val sunpositionRepository = SunpositionRepository()

    private val _uiState = MutableStateFlow(DayForecastUiState())
    val uiState: StateFlow<DayForecastUiState> = _uiState.asStateFlow()

    private val forecast = Query(
        function = { weatherRepository.getLocationForecast(_uiState.value.location) },
        scope = viewModelScope
    )

    private val sunMovement = Query(
        function = { sunpositionRepository.getSunMovement(_uiState.value.location) },
        scope = viewModelScope
    )

    // 1. Declarative combine block matching directly on state types
    val timelineState: StateFlow<QueryState<List<TimelineItem>>> = combine(
        forecast.state,
        sunMovement.state,
        _uiState
    ) { forecastState, sunState, uiState ->
        when {
            forecastState is QueryState.Error -> QueryState.Error(forecastState.exception)
            forecastState is QueryState.Success && sunState is QueryState.Success -> {
                QueryState.Success(
                    buildTimeline(forecastState.data, sunState.data, uiState.referenceTime)
                )
            }

            else -> QueryState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        // 2. Initial cast automatically resolves all Compose "getValue" type inference issues
        initialValue = QueryState.Loading as QueryState<List<TimelineItem>>
    )

    // 3. Pure function: takes data, transforms it, and returns the strictly typed UI list
    private fun buildTimeline(
        weatherData: List<WeatherDataPoint>,
        sunData: SunMovement,
        referenceTime: Instant
    ): List<TimelineItem> {
        val endOfWindow = referenceTime.plus(Duration.ofHours(24))

        val weatherItems = weatherData
            .map { it to Instant.parse(it.time) }
            .filter { (_, time) -> time.isBefore(endOfWindow) }
            .mapIndexed { index, (data, time) -> TimelineItem.Weather(time, data, index == 0) }

        val sunriseItems = sunData.sunriseTimes
            .map { OffsetDateTime.parse(it).toInstant() }
            .filter { it.isAfter(referenceTime) && it.isBefore(endOfWindow) }
            .map { TimelineItem.Sunrise(it) }

        val sunsetItems = sunData.sunsetTimes
            .map { OffsetDateTime.parse(it).toInstant() }
            .filter { it.isAfter(referenceTime) && it.isBefore(endOfWindow) }
            .map { TimelineItem.Sunset(it) }

        return (weatherItems + sunriseItems + sunsetItems).sortedBy { it.time }
    }

    fun updateLocation(location: LatLng) {
        _uiState.update { it.copy(location = location) }
        forecast.refetch()
        sunMovement.refetch()
    }

    fun updateReferenceTime(time: Instant) {
        _uiState.update { it.copy(referenceTime = time) }
        forecast.refetch()
        sunMovement.refetch()
    }
}
