package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import no.uio.ifi.in2000.team4.core.utils.convertRfcDateTimeToInstant
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastResponseDto
import no.uio.ifi.in2000.team4.ui.utils.location.limitedPrecision
import org.maplibre.android.geometry.LatLng
import kotlin.math.roundToInt
import javax.inject.Inject
import java.time.Instant

data class WeatherResult(
    val metaData: ResponseMetaData,
    val forecasts: ForecastResponseDto
)

data class ResponseMetaData(
    val expiresAt: Instant?,
    val lastUpdated: Instant?,
    val fetchedAt: Instant,
)
class WeatherDatasource @Inject constructor (
    // Add ktor client after refactor
) {
    private val locationForecastCompact = "/locationforecast/2.0/compact"
    private val nowcast = "nowcast/2.0/complete"

    suspend fun getCompactLocationForecast(coordinates: LatLng): WeatherResult =
        fetchWeatherData(coordinates, locationForecastCompact)

    suspend fun getNowcast(coordinates: LatLng): WeatherResult =
        fetchWeatherData(coordinates, nowcast)

    private suspend fun fetchWeatherData(coordinates: LatLng, path: String): WeatherResult {
        val baseUrl = "http://in2000.api.met.no/weatherapi"
        val reducedPrecision = coordinates.limitedPrecision(4)

        val response = client.get(baseUrl + path) {
            parameter("lat", reducedPrecision.latitude)
            parameter("lon", reducedPrecision.longitude)

            if (coordinates.altitude != 0.0) {
                parameter("altitude", coordinates.altitude.roundToInt())
            }
        }

        return WeatherResult(
            metaData = ResponseMetaData(
                expiresAt = response.headers["Expires"].convertRfcDateTimeToInstant(),
                lastUpdated = response.headers["Last-Modified"].convertRfcDateTimeToInstant(),
                fetchedAt = Instant.now()
            ),
            forecasts = response.body()
        )
    }
}