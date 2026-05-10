package no.uio.ifi.in2000.team4.data.weather.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.Location
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.mapper.toDomain
import no.uio.ifi.in2000.team4.data.weather.model.Cachable
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class ForecastRepository @Inject constructor(
    private val weatherDatasource: WeatherDatasource,
    private val textForecastRepository: TextForecastRepository,
    private val sunriseRepository: SunriseRepository
) {

    // Tmp: For testing
    val currentLocation = Location.DEFAULT // Later: Listen to DataStore currentLocation
//    val coordinates = currentLocation.coordinates

    // --- Flows / (Current Location Cache) --- //
    private val _nowcastFlow = MutableStateFlow<QueryState<Nowcast>>(QueryState.Loading)
    val nowcastFlow: StateFlow<QueryState<Nowcast>> = _nowcastFlow.asStateFlow()

    private val _forecastFlow = MutableStateFlow<QueryState<Forecast>>(QueryState.Loading)
    val forecastFlow: StateFlow<QueryState<Forecast>> = _forecastFlow.asStateFlow()

    private val _sunriseFlow = MutableStateFlow<QueryState<List<SunEvent>>>(QueryState.Loading)
    val sunriseFlow: StateFlow<QueryState<List<SunEvent>>> = _sunriseFlow.asStateFlow()

    private val _textForecastFlow = MutableStateFlow<QueryState<List<TextForecast>>>(QueryState.Loading)
    val textForecastFlow: StateFlow<QueryState<List<TextForecast>>> = _textForecastFlow.asStateFlow()

    // --- Update methods ---
    suspend fun getLatestWeatherData() {
        refreshNowcastIfExpired(currentLocation.coordinates)
        refreshForecastIfExpired(currentLocation.coordinates)
        refreshSunriseIfExpired(currentLocation.coordinates)
        refreshTextForecastIfExpired(currentLocation.coordinates)
    }

    // Remove before merge
    // Regarding loading state in data fetching:
    // Should the existing data remain visible until new data is available,
    // or should some form of loading indicator be shown instead?
    // Keeping the existing data may provide a better UI experience.

    private suspend fun refreshNowcastIfExpired(coordinates: Coordinates) {
//        if (isCacheExpired(_nowcastFlow.value)) { // comment back in after cache is implemented
        _nowcastFlow.value = QueryState.Loading
        _nowcastFlow.value = getNowcast(currentLocation.coordinates)
//        }
    }

    private suspend fun refreshForecastIfExpired(coordinates: Coordinates) {
//        if (isCacheExpired(_forecastFlow.value)) { // comment back in after cache is implemented
        _forecastFlow.value = QueryState.Loading
        _forecastFlow.value = getForecast(currentLocation.coordinates)
//        }
    }

    private suspend fun refreshSunriseIfExpired(coordinates: Coordinates) {
//        if (isCacheExpired(_forecastFlow.value)) { // comment back in after cache is implemented
        _sunriseFlow.value = QueryState.Loading
        _sunriseFlow.value = getSunrise(
            currentLocation.coordinates,
            date = LocalDate.now()
        )
//      }
    }

    private suspend fun refreshTextForecastIfExpired(coordinates: Coordinates) {
//        if (isCacheExpired(_forecastFlow.value)) { // comment back in after cache is implemented
        _textForecastFlow.value = QueryState.Loading
        _textForecastFlow.value = getTextForecast(currentLocation.coordinates)
//      }
    }

    // --- Get method for Map Marker ---

    /* Tmp. solution for Map Marker Weather Data for Map Screen on tap
    * On tap on map screen should not update current location and overwrite cache.
    * On nordic coordinates supported for now. Same issue as nowcast outside the Nordic countries */
    suspend fun getMapMarkerNowcast(coordinates: Coordinates) {
        getNowcast(coordinates)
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
        return QueryState.Error(e)
    }

    // private is commented out util WeatherRepository is deleted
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
        return QueryState.Error(e)
    }

    private suspend fun getSunrise(
        coordinates: Coordinates, date: LocalDate
    ): QueryState<List<SunEvent>> = try {
        val sunriseModel = sunriseRepository.getSunEventsFor24Hours(
            coordinates, Instant.now()
        )

        if (sunriseModel != null) {
            QueryState.Success(sunriseModel)
        } else {
            QueryState.Error(Exception("Data from API is missing"))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        return QueryState.Error(e)
    }

    private suspend fun getTextForecast(coordinates: Coordinates): QueryState<List<TextForecast>> =
        try {
            val textForecastModel = textForecastRepository.getForecastForNext24Hours(
                coordinates, Instant.now()
            )

            if (textForecastModel != null) {
                QueryState.Success(textForecastModel)
            } else {
                QueryState.Error(Exception("Data from API is missing"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return QueryState.Error(e)
        }

    private fun isCacheExpired(cacheable: Cachable?): Boolean =
        cacheable == null || (Instant.now() > cacheable.expiresAt)
}