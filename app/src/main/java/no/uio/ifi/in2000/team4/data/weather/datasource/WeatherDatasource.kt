package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.reducePrecision
import no.uio.ifi.in2000.team4.core.utils.convertRfcDateTimeToInstant
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.NowcastResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.SunriseResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastResponseDto
import java.time.Instant
import javax.inject.Inject

class WeatherDatasource @Inject constructor (
    // Add ktor client after refactor
) {
    private val forecastCompletePath = "/locationforecast/2.0/complete"
    private val nowcastPath = "/nowcast/2.0/complete"
    private val sunrisePath = "/sunrise/3.0/sun"
    private val textForecastPath = "/textforecast/3.0/landoverview"

    suspend fun fetchForecast(coordinates: Coordinates): ForecastResponseDto =
        fetchWeatherData(coordinates, forecastCompletePath)

    suspend fun fetchNowcast(coordinates: Coordinates): NowcastResponseDto =
        fetchWeatherData(coordinates, nowcastPath)

    suspend fun fetchSunrise(coordinates: Coordinates, date: String? = null): SunriseResponseDto =
        fetchWeatherData(coordinates, sunrisePath, date)

    suspend fun fetchTextForecast(coordinates: Coordinates): TextForecastResponseDto =
        fetchWeatherData(coordinates, textForecastPath)

    // TODO: Return header and body in a bundle or something?
    private suspend inline fun <reified T> fetchWeatherData(
        coordinates: Coordinates,
        path: String,
        date: String? = null // TODO: Sjekke opp hvilken datatype som er best
    ): T {
        val baseUrl = "https://in2000.api.met.no/weatherapi"
        val reducedPrecision = coordinates.reducePrecision(4)

        return client.get(baseUrl + path) {
            parameter("lat", reducedPrecision.latitude)
            parameter("lon", reducedPrecision.longitude)

            // TODO: Sørge for at date er på formatet YYYY-MM-DD
            date?.let {
                parameter("date", date)
            }
        }.body()
    }
}