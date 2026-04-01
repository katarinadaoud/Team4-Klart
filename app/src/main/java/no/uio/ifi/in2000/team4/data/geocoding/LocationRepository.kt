package no.uio.ifi.in2000.team4.data.geocoding

import no.uio.ifi.in2000.team4.data.geocoding.dto.PhotonFeatureDto
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import org.maplibre.android.geometry.LatLng

class LocationRepository {
    private val photonDatasource = PhotonDatasource()

    // Bias toward Norway so Norwegian cities rank higher
    private val norwayBias = LatLng(64.0, 12.0)

    // osm_values whose centroids can be in the sea for coastal municipalities
    private val excludedOsmValues = setOf("municipality", "county", "state", "country")

    suspend fun searchLocations(location: String): List<Place> {
        val photonResponses = photonDatasource.searchAddress(location, norwayBias)

        return photonResponses.features
            .map { response -> mapPlace(response) }
            .filter { it.osmValue !in excludedOsmValues }
            .sortedByDescending { it.countryCode == "NO" }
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
            city = response.properties.district,
            country = response.properties.country,
            countryCode = response.properties.countryCode,
            locality = response.properties.locality,
            coordinates = setCoordinates(response.geometry.coordinates),
            extent = response.properties.extent
        )
    }

    private fun setCoordinates(coordinates: List<Double>): LatLng =
        LatLng(coordinates[1], coordinates[0])
}