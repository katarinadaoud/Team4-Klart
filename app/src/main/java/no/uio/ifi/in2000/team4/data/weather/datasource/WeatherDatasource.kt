package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.reducePrecision
import no.uio.ifi.in2000.team4.core.utils.convertRfcDateTimeToInstant
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.NowcastResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.SunriseResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastResponseDto
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

data class ApiResponse<T>(
    val response: T,
    val fetchedAt: Instant,
    val expiresAt: Instant?,
)

interface WeatherDatasource {
    suspend fun fetchForecast(coordinates: Coordinates): ApiResponse<ForecastResponseDto>
    suspend fun fetchNowcast(coordinates: Coordinates): ApiResponse<NowcastResponseDto>
    suspend fun fetchSunrise(coordinates: Coordinates, date: LocalDate): ApiResponse<SunriseResponseDto>
    suspend fun fetchTextForecast(coordinates: Coordinates): ApiResponse<TextForecastResponseDto>
}

class WeatherDatasourceImpl @Inject constructor (
    private val client: HttpClient
): WeatherDatasource {
    private val forecastCompletePath = "/locationforecast/2.0/complete"
    private val nowcastPath = "/nowcast/2.0/complete"
    private val sunrisePath = "/sunrise/3.0/sun"
    private val textForecastPath = "/textforecast/3.0/landoverview"

    override suspend fun fetchForecast(coordinates: Coordinates): ApiResponse<ForecastResponseDto> =
        fetchWeatherData(coordinates, forecastCompletePath)

    override suspend fun fetchNowcast(coordinates: Coordinates): ApiResponse<NowcastResponseDto> =
        fetchWeatherData(coordinates, nowcastPath)

    override suspend fun fetchSunrise(coordinates: Coordinates, date: LocalDate): ApiResponse<SunriseResponseDto> =
        fetchWeatherData(coordinates, sunrisePath, date.toString())

    override suspend fun fetchTextForecast(coordinates: Coordinates): ApiResponse<TextForecastResponseDto> =
        fetchWeatherData(coordinates, textForecastPath)

    private suspend inline fun <reified T> fetchWeatherData(
        coordinates: Coordinates,
        path: String,
        date: String? = null
    ): ApiResponse<T> {
        val baseUrl = "https://in2000.api.met.no/weatherapi"
        val reducedPrecision = coordinates.reducePrecision(4)

        val response = client.get(baseUrl + path) {
            parameter("lat", reducedPrecision.latitude)
            parameter("lon", reducedPrecision.longitude)

            // TODO: Check date format
            date?.let {
                parameter("date", date)
            }
        }

        val expiresAt = response.headers[HttpHeaders.Expires]
            ?.let { // Is it safe to assume that expires is always present?
                it.convertRfcDateTimeToInstant()
            }

        return ApiResponse(
            response = response.body(),
            fetchedAt = Instant.now(),
            expiresAt = expiresAt,
        )

    }
}