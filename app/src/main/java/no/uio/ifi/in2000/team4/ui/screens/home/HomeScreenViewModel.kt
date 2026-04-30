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
import no.uio.ifi.in2000.team4.data.weather.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.NowcastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.SunTimes
import no.uio.ifi.in2000.team4.data.weather.model.PrecipitationPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.SunriseRepository
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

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
    val precipitationNowcast: List<PrecipitationPoint> = emptyList(),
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

// TODO: migrate to @HiltViewModel once LocationRepository/SunriseRepository
//       and their datasources gain @Inject constructors.
class HomeScreenViewModel : ViewModel() {
    private val weatherRepository = WeatherRepository(
        nowcastDataSource = NowcastDataSource(),
        forecastDataSource = ForecastDataSource(),
    )
    private val locationRepository = LocationRepository()
    private val sunriseRepository = SunriseRepository()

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

    private val sunriseQuery = Query(
        function = {
            val today = LocalDate.now()
            sunriseRepository.getSunTimesRange(
                _location.value,
                listOf(today, today.plusDays(1))
            )
        },
        viewModelScope
    )

    private val precipitationQuery = Query(
        function = { weatherRepository.getNowcastPrecipitation(_location.value) },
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
                    is QueryState.Success -> rebuildHourlyAndDaily(state.data)
                    else -> {}
                }
            }
        }

        viewModelScope.launch {
            sunriseQuery.state.collect { state ->
                when (state) {
                    is QueryState.Success -> {
                        // When sun times arrive, rebuild hourly items if forecast is ready
                        val forecastState = forecastQuery.state.value
                        if (forecastState is QueryState.Success) {
                            rebuildHourlyAndDaily(forecastState.data)
                        }
                    }
                    else -> {}
                }
            }
        }

        viewModelScope.launch {
            precipitationQuery.state.collect { state ->
                if (state is QueryState.Success) {
                    _uiState.update { it.copy(precipitationNowcast = state.data) }
                }
            }
        }
    }

    private fun rebuildHourlyAndDaily(forecast: List<WeatherDataPoint>) {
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

        val sunTimes = (sunriseQuery.state.value as? QueryState.Success)?.data
            ?: emptyList()
        val hourlyItems = buildHourlyItems(next24h, zone, sunTimes)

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
        zone: ZoneId,
        sunTimes: List<SunTimes>
    ): List<HourlyItem> {
        val items = mutableListOf<HourlyItem>()

        // Collect sun events that fall within the hourly range
        val sunEvents = buildSunEvents(hourlyData, zone, sunTimes)

        var sunEventIndex = 0

        hourlyData.forEachIndexed { index, dataPoint ->
            val zoned = Instant.parse(dataPoint.time).atZone(zone)
            val label = if (index == 0) "now" else "%d".format(zoned.hour)

            // Insert any sun events that fall before this hour
            while (sunEventIndex < sunEvents.size) {
                val event = sunEvents[sunEventIndex]
                val eventInstant = event.first
                if (eventInstant.isBefore(zoned.toInstant())) {
                    items.add(event.second)
                    sunEventIndex++
                } else {
                    break
                }
            }

            items.add(
                HourlyItem.Weather(
                    label = label,
                    temperature = dataPoint.temperature.toInt(),
                    weatherSymbol = dataPoint.weatherSymbol
                )
            )
        }

        // Insert any remaining sun events after the last hour
        while (sunEventIndex < sunEvents.size) {
            items.add(sunEvents[sunEventIndex].second)
            sunEventIndex++
        }

        return items
    }

    private fun buildSunEvents(
        hourlyData: List<WeatherDataPoint>,
        zone: ZoneId,
        sunTimes: List<SunTimes>
    ): List<Pair<Instant, HourlyItem>> {
        if (sunTimes.isEmpty()) return emptyList()

        val firstInstant = hourlyData.firstOrNull()?.let { Instant.parse(it.time) }
            ?: return emptyList()
        val lastInstant = hourlyData.lastOrNull()?.let { Instant.parse(it.time) }
            ?: return emptyList()

        val events = mutableListOf<Pair<Instant, HourlyItem>>()

        sunTimes.forEach { day ->
            day.sunrise?.let { sunrise ->
                val instant = sunrise.toInstant()
                if (instant.isAfter(firstInstant) && instant.isBefore(lastInstant)) {
                    val timeStr = "%d:%02d".format(sunrise.hour, sunrise.minute)
                    events.add(instant to HourlyItem.Sunrise(timeStr))
                }
            }
            day.sunset?.let { sunset ->
                val instant = sunset.toInstant()
                if (instant.isAfter(firstInstant) && instant.isBefore(lastInstant)) {
                    val timeStr = "%d:%02d".format(sunset.hour, sunset.minute)
                    events.add(instant to HourlyItem.Sunset(timeStr))
                }
            }
        }

        events.sortBy { it.first }
        return events
    }

    fun setLocation(location: Coordinates) {
        _location.value = location
        placeQuery.refetch()
        currentWeatherQuery.refetch()
        forecastQuery.refetch()
        sunriseQuery.refetch()
        precipitationQuery.refetch()
    }

    fun refresh() {
        currentWeatherQuery.refetch()
        forecastQuery.refetch()
        placeQuery.refetch()
        sunriseQuery.refetch()
        precipitationQuery.refetch()
    }
}
