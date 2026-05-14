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
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastResponseDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

interface WeatherDatasource {
    suspend fun fetchForecast(coordinates: Coordinates): ForecastResponseDto
    suspend fun fetchNowcast(coordinates: Coordinates): NowcastResponseDto
    suspend fun fetchSunrise(coordinates: Coordinates, date: LocalDate): SunriseResponseDto
    suspend fun fetchTextForecast(): TextForecastResponseDto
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
        fetchWeatherData(coordinates, sunrisePath, date)

    override suspend fun fetchTextForecast(): TextForecastResponseDto =
        fetchWeatherData(coordinates = null, textForecastPath)

    private suspend inline fun <reified T> fetchWeatherData(
        coordinates: Coordinates?,
        path: String,
        date: LocalDate? = null
    ): T {
        val baseUrl = "https://in2000.api.met.no/weatherapi"

        val response = client.get(baseUrl + path) {
            coordinates?.let {
                val reducedPrecision = coordinates.reducePrecision(4)
                parameter("lat", reducedPrecision.latitude)
                parameter("lon", reducedPrecision.longitude)
            }

            date?.let {
                val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                parameter("date", dateString)
            }
        }

        return response.body()
    }
}