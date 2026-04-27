package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepository
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class HomeUiState(
    val locationName: String? = null,
    val currentTemp: Int? = null,
    val currentWindSpeed: Double? = null,
    val currentHumidity: Double? = null,
    val weatherSymbol: WeatherSymbolCode? = null,
    val highTemp: Int? = null,
    val lowTemp: Int? = null,
    val hourlyItems: List<HourlyItem> = emptyList(),
    val dailyForecast: List<DailyForecast> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

sealed interface HourlyItem {
    data class Weather(
        val label: String,
        val temperature: Int,
        val weatherSymbol: WeatherSymbolCode?
    ) : HourlyItem

    data class Sunset(val time: String) : HourlyItem
    data class Sunrise(val time: String) : HourlyItem
}

data class DailyForecast(
    val date: LocalDate,
    val highTemp: Int,
    val lowTemp: Int,
    val weatherSymbol: WeatherSymbolCode?,
    val windSpeed: Double?,
    val precipitation: Boolean
)

class HomeScreenViewModel : ViewModel() {
    private val weatherRepository = WeatherRepository()
    private val locationRepository = LocationRepository()

    private val _location = MutableStateFlow(OSLO)
    val location: StateFlow<Coordinates> = _location.asStateFlow()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val placeQuery = Query(
        function = { locationRepository.reverseGeocode(_location.value) },
        viewModelScope
    )

    private val currentWeatherQuery = Query(
        function = { weatherRepository.getCurrentWeather(_location.value) },
        viewModelScope
    )

    private val forecastQuery = Query(
        function = { weatherRepository.getLocationForecast(_location.value) },
        viewModelScope
    )

    init {
        viewModelScope.launch {
            placeQuery.state.collect { state ->
                when (state) {
                    is QueryState.Success -> {
                        val place = state.data
                        val name = place?.city
                            ?: place?.district
                            ?: place?.locality
                            ?: place?.name
                        _uiState.update { it.copy(locationName = name) }
                    }
                    else -> {}
                }
            }
        }

        viewModelScope.launch {
            currentWeatherQuery.state.collect { state ->
                when (state) {
                    is QueryState.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is QueryState.Error -> _uiState.update {
                        it.copy(isLoading = false, error = state.exception.message)
                    }
                    is QueryState.Success -> {
                        val weather = state.data
                        _uiState.update {
                            it.copy(
                                currentTemp = weather?.temperature?.toInt(),
                                currentWindSpeed = weather?.windSpeed,
                                currentHumidity = weather?.humidity,
                                weatherSymbol = weather?.weatherSymbol,
                                isLoading = false,
                                error = null
                            )
                        }
                    }
                }
            }
        }

        viewModelScope.launch {
            forecastQuery.state.collect { state ->
                when (state) {
                    is QueryState.Success -> processForecast(state.data)
                    else -> {}
                }
            }
        }
    }

    private fun processForecast(forecast: List<WeatherDataPoint>) {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val todayPoints = forecast.filter {
            Instant.parse(it.time).atZone(zone).toLocalDate() == today
        }
        val high = todayPoints.maxOfOrNull { it.temperature }?.toInt()
        val low = todayPoints.minOfOrNull { it.temperature }?.toInt()

        val next24h = forecast.filter {
            val instant = Instant.parse(it.time)
            instant.isAfter(Instant.now().minusSeconds(3600)) &&
                instant.isBefore(Instant.now().plusSeconds(24 * 3600))
        }

        val hourlyItems = buildHourlyItems(next24h, zone)

        val daily = forecast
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
                    }
                )
            }

        _uiState.update {
            it.copy(
                highTemp = high,
                lowTemp = low,
                hourlyItems = hourlyItems,
                dailyForecast = daily
            )
        }
    }

    private fun buildHourlyItems(
        hourlyData: List<WeatherDataPoint>,
        zone: ZoneId
    ): List<HourlyItem> {
        val items = mutableListOf<HourlyItem>()

        // Track last known day/night state + the index where it was seen,
        // so we can detect transitions across neutral symbols (CLOUDY, FOG, etc.)
        var lastKnownDayNight: DayNight? = null
        var lastKnownIndex: Int = 0

        hourlyData.forEachIndexed { index, dataPoint ->
            val zoned = Instant.parse(dataPoint.time).atZone(zone)
            val label = if (index == 0) "now" else "%d".format(zoned.hour)

            val currentDayNight = dataPoint.weatherSymbol?.dayNight()

            // Check for a transition before adding this item
            if (currentDayNight != null && lastKnownDayNight != null && currentDayNight != lastKnownDayNight) {
                // Estimate the sun event time as the midpoint between the last known
                // day/night hour and the current one
                val prevTime = Instant.parse(hourlyData[lastKnownIndex].time)
                    .atZone(zone).toLocalTime()
                val currTime = zoned.toLocalTime()
                val midpoint = midTime(prevTime, currTime)

                if (lastKnownDayNight == DayNight.DAY) {
                    items.add(HourlyItem.Sunset(formatTime(midpoint)))
                } else {
                    items.add(HourlyItem.Sunrise(formatTime(midpoint)))
                }
            }

            if (currentDayNight != null) {
                lastKnownDayNight = currentDayNight
                lastKnownIndex = index
            }

            items.add(
                HourlyItem.Weather(
                    label = label,
                    temperature = dataPoint.temperature.toInt(),
                    weatherSymbol = dataPoint.weatherSymbol
                )
            )
        }

        return items
    }

    fun setLocation(location: Coordinates) {
        _location.value = location
        placeQuery.refetch()
        currentWeatherQuery.refetch()
        forecastQuery.refetch()
    }

    fun refresh() {
        currentWeatherQuery.refetch()
        forecastQuery.refetch()
        placeQuery.refetch()
    }
}

private enum class DayNight { DAY, NIGHT }

/**
 * Returns DAY or NIGHT only for symbols that have explicit day/night variants.
 * Neutral symbols (CLOUDY, RAIN, FOG, etc.) return null — they carry
 * no information about whether the sun is up or down.
 */
private fun WeatherSymbolCode.dayNight(): DayNight? = when {
    name.endsWith("_DAY") -> DayNight.DAY
    name.endsWith("_NIGHT") -> DayNight.NIGHT
    else -> null
}

private fun midTime(a: LocalTime, b: LocalTime): LocalTime {
    val aSeconds = a.toSecondOfDay().toLong()
    val bSeconds = b.toSecondOfDay().toLong()
    val mid = (aSeconds + bSeconds) / 2
    return LocalTime.ofSecondOfDay(mid)
}

private fun formatTime(time: LocalTime): String =
    "%d:%02d".format(time.hour, time.minute)
