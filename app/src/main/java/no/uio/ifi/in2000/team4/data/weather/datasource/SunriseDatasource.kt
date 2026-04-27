package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.reducePrecision
import io.ktor.client.HttpClient
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Serializable
data class SunriseResponseDto(
    val properties: SunriseProperties
)

@Serializable
data class SunriseProperties(
    val sunrise: SunEvent? = null,
    val sunset: SunEvent? = null
)

@Serializable
data class SunEvent(
    val time: String,
    val azimuth: Double? = null
)

data class SunTimes(
    val sunrise: ZonedDateTime?,
    val sunset: ZonedDateTime?
)

class SunriseDatasource(
    private val httpClient: HttpClient = client
) {

    suspend fun getSunTimes(
        coordinates: Coordinates,
        date: LocalDate = LocalDate.now()
    ): SunTimes? {
        val reduced = coordinates.reducePrecision(4)
        val zone = ZoneId.systemDefault()
        val offset = zone.rules.getOffset(date.atStartOfDay())
        val offsetStr = offset.toString().let {
            if (it == "Z") "+00:00" else it
        }

        val response: HttpResponse = httpClient.get(
            "https://in2000.api.met.no/weatherapi/sunrise/3.0/sun"
        ) {
            parameter("lat", reduced.latitude)
            parameter("lon", reduced.longitude)
            parameter("date", date.toString())
            parameter("offset", offsetStr)
        }

        if (response.status.value !in 200..299) return null

        val dto: SunriseResponseDto = response.body()
        val formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME

        return SunTimes(
            sunrise = dto.properties.sunrise?.time?.let {
                ZonedDateTime.parse(it, formatter)
            },
            sunset = dto.properties.sunset?.time?.let {
                ZonedDateTime.parse(it, formatter)
            }
        )
    }
}
