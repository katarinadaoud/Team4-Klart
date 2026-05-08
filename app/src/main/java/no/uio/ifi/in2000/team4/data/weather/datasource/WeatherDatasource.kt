package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.reducePrecision
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.NowcastResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.SunriseResponseDto
import java.time.LocalDate
import javax.inject.Inject

interface WeatherDatasource {
    suspend fun fetchForecast(coordinates: Coordinates): ForecastResponseDto
    suspend fun fetchNowcast(coordinates: Coordinates): NowcastResponseDto
    suspend fun fetchSunrise(coordinates: Coordinates, date: LocalDate): SunriseResponseDto
//    suspend fun fetchTextForecast(coordinates: Coordinates): TextForecastResponseDto
}

class WeatherDatasourceImpl @Inject constructor (
    private val client: HttpClient
): WeatherDatasource {
    private val forecastCompletePath = "/locationforecast/2.0/complete"
    private val nowcastPath = "/nowcast/2.0/complete"
    private val sunrisePath = "/sunrise/3.0/sun"
    private val textForecastPath = "/textforecast/3.0/landoverview"

    override suspend fun fetchForecast(coordinates: Coordinates): ForecastResponseDto =
        fetchWeatherData(coordinates, forecastCompletePath)

    override suspend fun fetchNowcast(coordinates: Coordinates): NowcastResponseDto =
        fetchWeatherData(coordinates, nowcastPath)

    override suspend fun fetchSunrise(coordinates: Coordinates, date: LocalDate): SunriseResponseDto =
        fetchWeatherData(coordinates, sunrisePath, date.toString())

//    suspend fun fetchTextForecast(coordinates: Coordinates): TextForecastResponseDto =
//        fetchWeatherData(coordinates, textForecastPath)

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