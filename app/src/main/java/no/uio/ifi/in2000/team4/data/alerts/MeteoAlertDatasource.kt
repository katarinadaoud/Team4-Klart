package no.uio.ifi.in2000.team4.data.alerts

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCode
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.MeteoAlertResponseDto
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

fun getDatetime(offsetDuration: Duration = 1.days): String {
    val now: Instant = Clock.System.now()
    val offset: Instant = now.minus(offsetDuration)

    return "$offset/$now"
}

fun getActive(offsetDuration: Duration): String {
    val now: Instant = Clock.System.now()
    val offset: Instant = now.minus(offsetDuration)

    return "$offset/$now"
}

class MeteoAlertDatasource {
    suspend fun getMeteoAlerts(countryCode: CountryCode = CountryCode.ALL): MeteoAlertResponseDto {
        val baseUrl = "https://api.meteogate.eu/warnings/collections/warnings/locations/"
        val language = "en-GB"

        val response = client.get(baseUrl + countryCode.code) {
            parameter("datetime", getDatetime(1.days))
            parameter("active", getActive(10.milliseconds))
            parameter("language", language)
        }

        return when (response.status) {
            HttpStatusCode.NoContent -> MeteoAlertResponseDto(
                type = "FeatureCollection",
                features = emptyList()
            )
            else -> response.body<MeteoAlertResponseDto>()
        }
    }
}