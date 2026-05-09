package no.uio.ifi.in2000.team4.data.weather.repository

import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.Location
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.mapper.toDomain
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import javax.inject.Inject

class ForecastRepository @Inject constructor(
    private val weatherDatasource: WeatherDatasource,
) {

    val currentLocation = Location // Later: Listen to DataStore currentLocation



    /* Tmp. solution for Map Marker Weather Data for Map Screen on tap
    * On tap on map screen should not update current location and overwrite cache.
    * On nordic coordinates supported for now. Same issue as nowcast outside the Nordic countries */
    private suspend fun getMapMarkerNowcast(coordinates: Coordinates) {
        getNowcast(coordinates)
    }

    private suspend fun getNowcast(coordinates: Coordinates): Nowcast? {
        val responseDto = weatherDatasource.fetchNowcast(coordinates)

        return responseDto.toDomain()
    }

    private suspend fun getForecast(coordinates: Coordinates): Forecast? =
        weatherDatasource.fetchForecast(coordinates).toDomain()
//
    // Work in Progress: Doesn't compile
//    private suspend fun getSunrise(coordinates: Coordinates, date: LocalDate): Forecast? =
//        weatherDatasource.fetchSunrise(coordinates, date).toDomain()
}