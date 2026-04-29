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
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.NowcastDataSource
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.repository.SunEvent
import no.uio.ifi.in2000.team4.data.weather.repository.SunpositionRepository
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import java.time.Instant
import java.time.ZoneId

sealed interface UiText {
    data class DynamicString(val value: String) : UiText
    class StringResource(val resId: Int, val args: List<Any> = emptyList()) : UiText
}

sealed interface IconType {
    data class Weather(val symbolCode: String) : IconType
    data object Sunrise : IconType
    data object Sunset : IconType
}

data class TimelineCellModel(
    val id: String,
    val topText: UiText,
    val bottomText: UiText,
    val icon: IconType
)

data class DayForecastUiState(
    val referenceTime: Instant = Instant.now(),
    val location: Coordinates = Coordinates(0.0, 0.0)
)

// --- VIEWMODEL ---

class DayForecastWidgetViewModel : ViewModel() {
    private val weatherRepository = WeatherRepository(
        nowcastDataSource = NowcastDataSource(), // Tmp. solution until weather classes are refactored
        forecastDataSource = ForecastDataSource()
    )
    private val sunpositionRepository = SunpositionRepository()

    private val _uiState = MutableStateFlow(DayForecastUiState())
    val uiState: StateFlow<DayForecastUiState> = _uiState.asStateFlow()

    private val forecast = Query(
        function = {
            weatherRepository.get24HourForecast(
                _uiState.value.location,
                _uiState.value.referenceTime
            )
        },
        scope = viewModelScope
    )

    private val sunEvents = Query(
        function = {
            sunpositionRepository.getSunEventsFor24Hours(
                _uiState.value.location,
                _uiState.value.referenceTime
            )
        },
        scope = viewModelScope
    )

    val timelineState: StateFlow<QueryState<List<TimelineCellModel>>> = combine(
        forecast.state,
        sunEvents.state
    ) { forecastState, sunState ->
        when {
            forecastState is QueryState.Error -> QueryState.Error(forecastState.exception)
            forecastState is QueryState.Success && sunState is QueryState.Success -> {
                QueryState.Success(buildTimeline(forecastState.data, sunState.data))
            }

            else -> QueryState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QueryState.Loading as QueryState<List<TimelineCellModel>>
    )

    private fun buildTimeline(
        weatherData: List<WeatherDataPoint>,
        sunData: List<SunEvent>
    ): List<TimelineCellModel> {
        val weatherItems = weatherData.mapIndexed { index, data ->
            val localTime = Instant.parse(data.time).atZone(ZoneId.systemDefault())

            TimelineCellModel(
                id = data.time,
                topText = if (index == 0) UiText.StringResource(R.string.now)
                else UiText.DynamicString(localTime.hour.toString()),
                bottomText = UiText.StringResource(
                    R.string.format_temperature_celsius,
                    listOf(data.temperature)
                ),
                icon = data.weatherSymbol?.let { IconType.Weather(it.name) } ?: IconType.Weather("")
            )
        }

        val sunTimelineItems = sunData.map { event ->
            val localTime = event.time.atZone(ZoneId.systemDefault())
            val timeString = "%02d:%02d".format(localTime.hour, localTime.minute)

            when (event) {
                is SunEvent.Sunrise -> TimelineCellModel(
                    id = "${event.time}_sunrise",
                    topText = UiText.DynamicString(timeString),
                    bottomText = UiText.StringResource(R.string.astronomy_sunrise),
                    icon = IconType.Sunrise
                )

                is SunEvent.Sunset -> TimelineCellModel(
                    id = "${event.time}_sunset",
                    topText = UiText.DynamicString(timeString),
                    bottomText = UiText.StringResource(R.string.astronomy_sunset),
                    icon = IconType.Sunset
                )
            }
        }

        return (weatherItems + sunTimelineItems).sortedBy { it.id }
    }

    fun updateParams(newLocation: Coordinates, newTime: Instant) {
        val currentState = _uiState.value
        if (currentState.location != newLocation || currentState.referenceTime != newTime) {
            _uiState.update { it.copy(location = newLocation, referenceTime = newTime) }
            forecast.refetch()
            sunEvents.refetch()
        }
    }
}