package no.uio.ifi.in2000.team4.data.weather.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.Location
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.mapper.toDomain
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import java.time.Instant
import javax.inject.Inject

class ForecastRepository @Inject constructor(
    private val weatherDatasource: WeatherDatasource,
    private val textForecastRepository: DayTextForecastRepository
) {

    // Tmp: For testing
    val currentLocation = Location.DEFAULT // Later: Listen to DataStore currentLocation
//    val coordinates = currentLocation.coordinates

    // --- Flows --- //
    private val _nowcastFlow = MutableStateFlow<Nowcast?>(null)
    val nowcastFlow: StateFlow<Nowcast?> = _nowcastFlow.asStateFlow()

    private val _forecastFlow = MutableStateFlow<Forecast?>(null)
    val forecastFlow: StateFlow<Forecast?> = _forecastFlow.asStateFlow()

    private val _sunriseFlow = MutableStateFlow<SunEvent?>(null)
    val sunriseFlow: StateFlow<SunEvent?> = _sunriseFlow.asStateFlow()

    private val _textForecastFlow = MutableStateFlow<List<TextForecast>>(emptyList())
    val textForecastFlow: StateFlow<List<TextForecast>> = _textForecastFlow.asStateFlow()

    // --- Update methods ---

    // TODO: Create update method per domain model

    // --- Get method for Map Marker ---

    /* Tmp. solution for Map Marker Weather Data for Map Screen on tap
    * On tap on map screen should not update current location and overwrite cache.
    * On nordic coordinates supported for now. Same issue as nowcast outside the Nordic countries */
    private suspend fun getMapMarkerNowcast(coordinates: Coordinates) {
        getNowcast(coordinates)
    }

    // --- Private get methods ---

    private suspend fun getNowcast(coordinates: Coordinates): Nowcast? {
        val responseDto = weatherDatasource.fetchNowcast(coordinates)

        return responseDto.toDomain()
    }

    private suspend fun getForecast(coordinates: Coordinates): Forecast? =
        weatherDatasource.fetchForecast(coordinates).toDomain()

    //
    // Work in Progress: Doesn't compile
//    private suspend fun getSunrise(coordinates: Coordinates, date: LocalDate): SunEvent? =
//        weatherDatasource.fetchSunrise(coordinates, date).toDomain()

    private suspend fun getTextForecast(): List<TextForecast> {
        return textForecastRepository.getForecastForNext24Hours(
            currentLocation.coordinates, //
            Instant.now()
        )
    }

    // Create helper fun to check if cache is outdated


}