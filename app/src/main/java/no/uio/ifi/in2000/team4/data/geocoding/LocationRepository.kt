package no.uio.ifi.in2000.team4.data.geocoding

import no.uio.ifi.in2000.team4.data.geocoding.dto.PhotonFeatureDto
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.core.model.Coordinates
import javax.inject.Inject

interface LocationRepositoryInterface {
    suspend fun searchLocations(location: String): List<Place>
    suspend fun reverseGeocode(location: Coordinates): Place?
}

class LocationRepository @Inject constructor() : LocationRepositoryInterface {
    private val photonDatasource: PhotonDatasourceInterface = PhotonDatasource()
    override suspend fun searchLocations(location: String): List<Place> {
        val photonResponses = photonDatasource.searchAddress(location)

        val places = photonResponses.features
            .map { response ->
                mapPlace(response)
            }

        return places
    }

    override suspend fun reverseGeocode(location: Coordinates): Place? {
        val photonResponses = photonDatasource.reverseGeocode(location)

        val place = photonResponses.features
            .firstOrNull()

        if (place == null) {
            return null
        }

        return mapPlace(place)
    }

    private fun mapPlace(response: PhotonFeatureDto): Place {
        return Place(
            osmKey = response.properties.osmKey,
            osmValue = response.properties.osmValue,
            type = response.properties.type,
            name = response.properties.name,
            postCode = response.properties.postCode,
            street = response.properties.street,
            houseNumber = response.properties.houseNumber,
            district = response.properties.district,
            city = response.properties.city,
            country = response.properties.country,
            countryCode = response.properties.countryCode,
            locality = response.properties.locality,
            coordinates = setCoordinates(response.geometry.coordinates),
            extent = response.properties.extent
        )
    }

    private fun setCoordinates(coordinates: List<Double>): Coordinates =
        Coordinates(coordinates[1], coordinates[0])
}