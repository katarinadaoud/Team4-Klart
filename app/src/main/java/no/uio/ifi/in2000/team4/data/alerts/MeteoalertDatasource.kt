package no.uio.ifi.in2000.team4.data.alerts

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCodes
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.MeteoalarmResponseDto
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

class MeteoalertDatasource {
    suspend fun getMeteoalerts(countryCode: CountryCodes = CountryCodes.ALL) : MeteoalarmResponseDto  {
        val baseUrl = "https://api.meteogate.eu/warnings/collections/warnings/locations/"
        val language = "en-GB"

        return client.get(baseUrl + countryCode.code) {
            parameter("datetime", getDatetime(1.days))
            parameter("active", getActive(10.milliseconds))
            parameter("language", language)

            header(HttpHeaders.Accept, "application/geo+json")
            header(HttpHeaders.ContentType, ContentType.Application.Json)
        }
            .body<MeteoalarmResponseDto>()
    }
}