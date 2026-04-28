package no.uio.ifi.in2000.team4.data.weather.repository

import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.mapper.toDomain
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataBundle
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import org.maplibre.android.geometry.LatLng
import javax.inject.Inject

class NowcastRepository @Inject constructor(
    private val weatherDatasource: WeatherDatasource,
    private val forecastRepository: WeatherRepository,
) {

    // To save time on architectural choices, this repository currently
    // acts as an orchestrator. This needs to be changed.

    suspend fun getWeather(coordinates: Coordinates): WeatherDataBundle {
        val nowcast = getNowcast(coordinates)
//        val forecast = getForecast(coordinates)
        return WeatherDataBundle(
            nowcast = nowcast,
//            forecast = forecast
        )
    }

    private suspend fun getNowcast(coordinates: Coordinates): Nowcast? {
        val responseDto = weatherDatasource.getNowcast(coordinates)

        return responseDto.toDomain()
    }

    private suspend fun getForecast(coordinates: LatLng): List<WeatherDataPoint> =
        forecastRepository.getLocationForecast(coordinates)
}