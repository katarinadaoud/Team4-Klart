package no.uio.ifi.in2000.team4.data.geocoding

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.geocoding.dto.PhotonResponseDto
import javax.inject.Inject

interface PhotonDatasourceInterface {
    suspend fun searchAddress(
        address: String,
        locationBias: Coordinates? = null
    ): PhotonResponseDto

    suspend fun reverseGeocode(
        coordinates: Coordinates
    ): PhotonResponseDto
}

class PhotonDatasource @Inject constructor(
    private val client: HttpClient
) : PhotonDatasourceInterface {
    override suspend fun searchAddress(
        address: String,
        locationBias: Coordinates?
    ): PhotonResponseDto {

        val baseUrl = "https://photon.komoot.io/api/"
        val response = client.get(baseUrl) {
            parameter("q", address)
            parameter("limit", 10)
            /* add "osm_tag" here to broaden search results form geocoding.
            Intentionally left blank for now to save time, aka. all results are passed through */
//            parameter("osm_tag", "place")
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

    override suspend fun reverseGeocode(
        coordinates: Coordinates
    ): PhotonResponseDto {

        val baseUrl = "https://photon.komoot.io/reverse"
        val response = client.get(baseUrl) {
            parameter("lat", coordinates.latitude)
            parameter("lon", coordinates.longitude)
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