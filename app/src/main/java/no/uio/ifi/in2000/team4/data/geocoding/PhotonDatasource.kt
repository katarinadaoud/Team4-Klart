package no.uio.ifi.in2000.team4.data.geocoding

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import no.uio.ifi.in2000.team4.data.geocoding.dto.PhotonResponseDto
import no.uio.ifi.in2000.team4.data.network.KtorClient.client

class PhotonDatasource {
    suspend fun searchAddress(
        address: String = "Institutt for informatikk", // Only for testing before HomeScreenViewModel is implemented. Delete before merging to main
        lat: Double? = null,
        lon: Double? = null
    ): PhotonResponseDto {

        val baseUrl = "https://photon.komoot.io/api/"
        val response = client.get(baseUrl) {
            parameter("q", address)
            if (lat != null) { parameter("lat", lat) }
            if (lon != null) { parameter("lon", lon) }
        }

        return when (response.status) {
            HttpStatusCode.NoContent -> PhotonResponseDto(
                type = "FeatureCollection",
                features = emptyList()
            )
            else -> response.body<PhotonResponseDto>()
        }
    }
}