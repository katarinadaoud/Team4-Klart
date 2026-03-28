package no.uio.ifi.in2000.team4.data.geocoding

import no.uio.ifi.in2000.team4.data.geocoding.dto.PhotonFeatureDto
import no.uio.ifi.in2000.team4.data.geocoding.models.Coordinates
import no.uio.ifi.in2000.team4.data.geocoding.models.Place

class LocationRepository {
    private val photonDatasource = PhotonDatasource()

    suspend fun searchLocations(location: String): List<Place> {
        val photonResponses = photonDatasource.searchAddress(location)

        val places = photonResponses.features
            .map { response ->
                mapPlace(response) }

        return places
    }

    private fun mapPlace(response: PhotonFeatureDto): Place {
        return Place(
            type = response.properties.type,
            name = response.properties.name,
            postCode = response.properties.postCode,
            street = response.properties.street,
            houseNumber = response.properties.houseNumber,
            district = response.properties.district,
            city = response.properties.district,
            country = response.properties.country,
            countryCode = response.properties.countryCode,
            locality = response.properties.locality,
            coordinates = response.geometry.coordinates.toCoordinates(),
            extent = response.properties.extent
        )
    }

    // Unsure which of the functions to prefer
    private fun List<Double>.toCoordinates(): Coordinates? =
        takeIf { it.size > 1}?.let {Coordinates(it[0], it[1]) }

    private fun setCoordinates(coordinates: List<Double>): Coordinates? =
        if (coordinates.size < 2) null else Coordinates(coordinates[0], coordinates[1])

}