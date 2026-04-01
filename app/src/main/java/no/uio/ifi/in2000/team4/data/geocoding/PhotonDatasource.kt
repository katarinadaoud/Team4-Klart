package no.uio.ifi.in2000.team4.data.geocoding

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import no.uio.ifi.in2000.team4.data.geocoding.dto.PhotonResponseDto
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import org.maplibre.android.geometry.LatLng

class PhotonDatasource {
    suspend fun searchAddress(
        address: String,
        locationBias: LatLng? = null
    ): PhotonResponseDto {

        val baseUrl = "https://photon.komoot.io/api/"
        val response = client.get(baseUrl) {
            parameter("q", address)
            parameter("limit", 10)
            parameter("osm_tag", "place")
            if (locationBias != null) {
                parameter("lat", locationBias.latitude)
                parameter("lon", locationBias.longitude)
            }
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