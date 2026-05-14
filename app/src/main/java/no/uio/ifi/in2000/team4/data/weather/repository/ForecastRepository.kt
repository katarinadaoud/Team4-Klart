package no.uio.ifi.in2000.team4.data.weather.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.location.LocationRepository
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.mapper.toDomain
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class ForecastRepository @Inject constructor(
    private val weatherDatasource: WeatherDatasource,
    private val textForecastRepository: TextForecastRepository,
    private val sunriseRepository: SunriseRepository,
    private val locationRepository: LocationRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // --- Flows / (Current Location Cache) --- //
    private val _nowcastFlow = MutableStateFlow<QueryState<Nowcast>>(QueryState.Loading)
    val nowcastFlow: StateFlow<QueryState<Nowcast>> = _nowcastFlow.asStateFlow()

    private val _forecastFlow = MutableStateFlow<QueryState<Forecast>>(QueryState.Loading)
    val forecastFlow: StateFlow<QueryState<Forecast>> = _forecastFlow.asStateFlow()

    private val _sunriseFlow = MutableStateFlow<QueryState<List<SunEvent>>>(QueryState.Loading)
    val sunriseFlow: StateFlow<QueryState<List<SunEvent>>> = _sunriseFlow.asStateFlow()

    private val _textForecastFlow = MutableStateFlow<QueryState<List<TextForecast>>>(QueryState.Loading)
    val textForecastFlow: StateFlow<QueryState<List<TextForecast>>> = _textForecastFlow.asStateFlow()

    init {
        scope.launch {
            locationRepository.locationFlow
                .distinctUntilChanged()
                .collectLatest { location ->
                    refreshAll(location.coordinates)
                }
        }
    }

    private suspend fun refreshAll(coordinates: Coordinates) {
        _nowcastFlow.value = QueryState.Loading
        _forecastFlow.value = QueryState.Loading
        _sunriseFlow.value = QueryState.Loading
        _textForecastFlow.value = QueryState.Loading

        _nowcastFlow.value = getNowcast(coordinates)
        _forecastFlow.value = getForecast(coordinates)
        _sunriseFlow.value = getSunrise(coordinates)
        _textForecastFlow.value = getTextForecast(coordinates)
    }

    suspend fun getLatestWeatherData() {
        // Triggers a re-read of the current location and refresh
        // For manual pull-to-refresh scenarios
        locationRepository.locationFlow.collectLatest { location ->
            refreshAll(location.coordinates)
            return@collectLatest
        }
    }

    // --- Get method for Map Marker ---
    suspend fun getMapMarkerNowcast(coordinates: Coordinates): QueryState<Nowcast> {
        return getNowcast(coordinates)
    }

    suspend fun getMapMarkerForecast(coordinates: Coordinates): QueryState<Forecast> {
        return getForecast(coordinates)
    }

    // --- Private get methods ---
    private suspend fun getNowcast(coordinates: Coordinates): QueryState<Nowcast> = try {
        val responseDto = weatherDatasource.fetchNowcast(coordinates)
        val nowcastModel = responseDto.toDomain()

        if (nowcastModel != null) {
            QueryState.Success(nowcastModel)
        } else {
            QueryState.Error(Exception("Data from API is missing"))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        QueryState.Error(e)
    }

    private suspend fun getForecast(coordinates: Coordinates): QueryState<Forecast> = try {
        val responseDto = weatherDatasource.fetchForecast(coordinates)
        val forecastModel = responseDto.toDomain()

        if (forecastModel != null) {
            QueryState.Success(forecastModel)
        } else {
            QueryState.Error(Exception("Data from API is missing"))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        QueryState.Error(e)
    }

    private suspend fun getSunrise(
        coordinates: Coordinates
    ): QueryState<List<SunEvent>> = try {
        val sunriseModel = sunriseRepository.getSunEventsFor24Hours(
            coordinates, Instant.now()
        )
        QueryState.Success(sunriseModel)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        QueryState.Error(e)
    }

    private suspend fun getTextForecast(coordinates: Coordinates): QueryState<List<TextForecast>> =
        try {
            val textForecastModel = textForecastRepository.getForecastForNext24Hours(
                coordinates, Instant.now()
            )
            QueryState.Success(textForecastModel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            QueryState.Error(e)
        }
}
