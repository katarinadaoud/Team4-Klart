package no.uio.ifi.in2000.team4.data.geocoding

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.geocoding.dto.GeometryDto
import no.uio.ifi.in2000.team4.data.geocoding.dto.PhotonFeatureDto
import no.uio.ifi.in2000.team4.data.geocoding.dto.PhotonPropertiesDto
import no.uio.ifi.in2000.team4.data.geocoding.dto.PhotonResponseDto
import org.junit.Test

class GeocodingRepositoryTest {
    @Test
    fun repository_returnsFirstResult() = runTest {
        val repository = GeocodingRepository(FakePhotonDatasource())

        val result = repository.reverseGeocode(Coordinates(0.0, 1.0))
        println(result)
        assert(result != null && result.type == "test_1")
    }

    @Test
    fun repository_returnsNullOnNoResults() = runTest {
        val repository = GeocodingRepository(FakePhotonDatasource())

        val result = repository.reverseGeocode(Coordinates(0.0, 2.0))
        assert(result == null)
    }
}

class FakePhotonDatasource : PhotonDatasourceInterface {
    val feature = { type: String ->
        PhotonFeatureDto(
            "Test", properties = PhotonPropertiesDto(
                osmId = 0,
                osmType = "Test",
                type = type
            ),
            geometry = GeometryDto(type = "Test", coordinates = listOf(0.0, 0.0))
        )
    }

    override suspend fun searchAddress(
        address: String,
        locationBias: Coordinates?
    ): PhotonResponseDto {
        throw Exception("Not implemented")
    }

    override suspend fun reverseGeocode(coordinates: Coordinates): PhotonResponseDto {
        if (coordinates.longitude == 2.0) {
            return PhotonResponseDto(
                type = "FeatureCollection",
                features = emptyList()
            )
        }

        return PhotonResponseDto(
            type = "FeatureCollection",
            features = listOf(
                feature("test_1"),
                feature("test_2")
            )
        )
    }
}
