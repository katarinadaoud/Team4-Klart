package no.uio.ifi.in2000.team4.data.uv

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.uv.dtos.UvForecastRequest
import no.uio.ifi.in2000.team4.data.uv.dtos.UvForecastResponseDto
import no.uio.ifi.in2000.team4.data.uv.dtos.UvLocationRequest
import javax.inject.Inject

class NiluDatasource @Inject constructor(
    private val client: HttpClient
) {
    suspend fun fetchUvForecast(coordinates: Coordinates): UvForecastResponseDto {
        val response = client.post("https://uv.nilu.no/api/forecast") {
            contentType(ContentType.Application.Json)
            setBody(
                UvForecastRequest(
                    locations = listOf(
                        UvLocationRequest(
                            latitude = coordinates.latitude,
                            longitude = coordinates.longitude
                        )
                    )
                )
            )
        }

        return response.body()
    }
}
