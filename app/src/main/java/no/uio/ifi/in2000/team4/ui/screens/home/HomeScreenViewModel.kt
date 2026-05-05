package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepository
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.NowcastDataSource
import no.uio.ifi.in2000.team4.data.weather.model.PrecipitationPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.SunEvent
import no.uio.ifi.in2000.team4.data.weather.repository.SunpositionRepository
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import java.time.Instant
import java.time.LocalDate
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
    val precipitationNowcast: List<PrecipitationPoint> = emptyList(),
    val alerts: List<WeatherAlert> = emptyList(),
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

// TODO: migrate to @HiltViewModel once LocationRepository/SunpositionRepository
//       and their datasources gain @Inject constructors.
class HomeScreenViewModel : ViewModel() {
    private val weatherRepository = WeatherRepository(
        nowcastDataSource = NowcastDataSource(),
        forecastDataSource = ForecastDataSource(),
    )
    private val locationRepository = LocationRepository()
    private val sunpositionRepository = SunpositionRepository()
    private val alertsRepository = AlertsRepository()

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
            sunpositionRepository.getSunEventsFor24Hours(
                _location.value,
                Instant.now()
            )
        },
        viewModelScope
    )

    private val precipitationQuery = Query(
        function = { weatherRepository.getNowcastPrecipitation(_location.value) },
        viewModelScope
    )

    private val alertsQuery = Query(
        function = { alertsRepository.getAlertsForLocation(_location.value) },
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

        viewModelScope.launch {
            alertsQuery.state.collect { state ->
                if (state is QueryState.Success) {
                    _uiState.update { it.copy(alerts = state.data) }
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

        val sunEvents = (sunriseQuery.state.value as? QueryState.Success)?.data
            ?: emptyList()
        val hourlyItems = buildHourlyItems(next24h, zone, sunEvents)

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
        sunEvents: List<SunEvent>
    ): List<HourlyItem> {
        val items = mutableListOf<HourlyItem>()
        val sortedEvents = sunEvents.sortedBy { it.time }
        var sunEventIndex = 0

        fun emitSunEvent(event: SunEvent) {
            val zoned = event.time.atZone(zone)
            val label = "%d:%02d".format(zoned.hour, zoned.minute)
            items.add(
                when (event) {
                    is SunEvent.Sunrise -> HourlyItem.Sunrise(label)
                    is SunEvent.Sunset -> HourlyItem.Sunset(label)
                }
            )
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

            items.add(
                HourlyItem.Weather(
                    label = label,
                    temperature = dataPoint.temperature.toInt(),
                    weatherSymbol = dataPoint.weatherSymbol
                )
            )
        }

        while (sunEventIndex < sortedEvents.size) {
            emitSunEvent(sortedEvents[sunEventIndex])
            sunEventIndex++
        }

        return items
    }

    fun setLocation(location: Coordinates) {
        _location.value = location
        placeQuery.refetch()
        currentWeatherQuery.refetch()
        forecastQuery.refetch()
        sunriseQuery.refetch()
        precipitationQuery.refetch()
        alertsQuery.refetch()
    }

    fun refresh() {
        currentWeatherQuery.refetch()
        forecastQuery.refetch()
        placeQuery.refetch()
        sunriseQuery.refetch()
        precipitationQuery.refetch()
        alertsQuery.refetch()
    }
}
