package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.reducePrecision
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.NowcastResponseDto
import kotlin.math.roundToInt
import javax.inject.Inject

class WeatherDatasource @Inject constructor (
    // Add ktor client after refactor
) {
    private val locationForecastCompact = "/locationforecast/2.0/compact"
    private val nowcast = "/nowcast/2.0/complete"

    suspend fun getCompactLocationForecast(coordinates: Coordinates): ForecastResponseDto =
        fetchWeatherData(coordinates, locationForecastCompact)

    suspend fun getNowcast(coordinates: Coordinates): NowcastResponseDto =
        fetchWeatherData(coordinates, nowcast)

    private suspend inline fun <reified T> fetchWeatherData(
        coordinates: Coordinates, path: String
    ): T {
        val baseUrl = "https://in2000.api.met.no/weatherapi"
        val reducedPrecision = coordinates.reducePrecision(4)

        return client.get(baseUrl + path) {
            parameter("lat", reducedPrecision.latitude)
            parameter("lon", reducedPrecision.longitude)

            if (coordinates.altitude != 0.0) {
                parameter("altitude", coordinates.altitude.roundToInt())
            }
        }.body()
    }
}