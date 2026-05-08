package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.reducePrecision
import no.uio.ifi.in2000.team4.data.weather.dto.SunriseResponseDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class SunriseDataSource @Inject constructor(
    private val client: HttpClient
) {

    suspend fun getSunriseData(
        coordinates: Coordinates,
        date: LocalDate = LocalDate.now(),
        offset: String = "+01:00" // Optional: Adjust for Norwegian time zone differences
    ): SunriseResponseDto {

        // Trimming precision to hit MET Norway cache efficiently
        val reducedPrecision = coordinates.reducePrecision(4)
        val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)

        return client.get("https://in2000.api.met.no/weatherapi/sunrise/3.0/sun") {
            parameter("lat", reducedPrecision.latitude)
            parameter("lon", reducedPrecision.longitude)
            parameter("date", dateString)
            parameter("offset", offset)
        }.body()
    }
}