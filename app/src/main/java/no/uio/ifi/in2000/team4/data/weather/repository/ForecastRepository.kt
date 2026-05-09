package no.uio.ifi.in2000.team4.data.weather.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.Location
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.mapper.toDomain
import no.uio.ifi.in2000.team4.data.weather.model.Cachable
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

class ForecastRepository @Inject constructor(
    private val weatherDatasource: WeatherDatasource,
    private val textForecastRepository: TextForecastRepository,
    private val sunriseRepository: SunriseRepository
) {

    // Tmp: For testing
    val currentLocation = Location.DEFAULT // Later: Listen to DataStore currentLocation
//    val coordinates = currentLocation.coordinates

    // --- Flows / (Current Location Cache) --- //
    private val _nowcastFlow = MutableStateFlow<Nowcast?>(null)
    val nowcastFlow: StateFlow<Nowcast?> = _nowcastFlow.asStateFlow()

    private val _forecastFlow = MutableStateFlow<Forecast?>(null)
    val forecastFlow: StateFlow<Forecast?> = _forecastFlow.asStateFlow()

    private val _sunriseFlow = MutableStateFlow<SunEvent?>(null)
    val sunriseFlow: StateFlow<SunEvent?> = _sunriseFlow.asStateFlow()

    private val _textForecastFlow = MutableStateFlow<List<TextForecast>>(emptyList())
    val textForecastFlow: StateFlow<List<TextForecast>> = _textForecastFlow.asStateFlow()

    // --- Update methods ---
    suspend fun getLatestWeatherData() {
        refreshNowcastIfExpired(currentLocation.coordinates)
        refreshForecastIfExpired(currentLocation.coordinates)
        refreshSunriseIfExpired(currentLocation.coordinates)
        refreshTextForecastIfExpired(currentLocation.coordinates)
    }

    private suspend fun refreshNowcastIfExpired(coordinates: Coordinates) {
        if (isCacheExpired(_nowcastFlow.value)) {
            _nowcastFlow.value = getNowcast(currentLocation.coordinates)
        }
    }

    private suspend fun refreshForecastIfExpired(coordinates: Coordinates) {
        if (isCacheExpired(_forecastFlow.value)) {
            _forecastFlow.value = getForecast(currentLocation.coordinates)
        }
    }

private suspend fun refreshSunriseIfExpired(coordinates: Coordinates) {
    getSunrise(
        coordinates = coordinates,
        date = LocalDate.now()
    )
    // TODO: Change to lines below after Sun models are made cachable

//        if (isCacheExpired(_sunriseFlow.value)) {
//            _sunriseFlow.value = getSunrise(currentLocation.coordinates)
}

    private suspend fun refreshTextForecastIfExpired(coordinates: Coordinates) {
        getTextForecast(coordinates)

    // TODO: Change to lines below after TextForecast models are made cachable

    //        if (isCacheExpired(_textForecastFlow.value.firstOrNull())) {
//            _textForecastFlow.value = getTextForecast(currentLocation.coordinates)
//        }
    }

    // --- Get method for Map Marker ---

    /* Tmp. solution for Map Marker Weather Data for Map Screen on tap
    * On tap on map screen should not update current location and overwrite cache.
    * On nordic coordinates supported for now. Same issue as nowcast outside the Nordic countries */
    suspend fun getMapMarkerNowcast(coordinates: Coordinates) {
        getNowcast(coordinates)
    }

    // --- Private get methods ---
    // private is commented out util WeatherRepository is deleted
    /*private*/ suspend fun getNowcast(coordinates: Coordinates): Nowcast? {
        val responseDto = weatherDatasource.fetchNowcast(coordinates) // Add QueryState her

        return responseDto.toDomain()
    }
    // private is commented out util WeatherRepository is deleted
    /*private*/ suspend fun getForecast(coordinates: Coordinates): Forecast? =
        weatherDatasource.fetchForecast(coordinates).toDomain()

    private suspend fun getSunrise(coordinates: Coordinates, date: LocalDate): List<SunEvent> =
        sunriseRepository.getSunEventsFor24Hours(coordinates, Instant.now())

    private suspend fun getTextForecast(coordinates: Coordinates): List<TextForecast> {
        return textForecastRepository.getForecastForNext24Hours(
            coordinates,
            Instant.now()
        )
    }

    private fun isCacheExpired(cacheable: Cachable?): Boolean =
        cacheable == null || (Instant.now() > cacheable.expiresAt)
}