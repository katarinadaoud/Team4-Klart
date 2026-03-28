package no.uio.ifi.in2000.team4.data.geocoding.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PhotonResponseDto(
    val type: String,
    val features: List<PhotonFeatureDto>,
)

@Serializable
data class PhotonFeatureDto(
    val type: String,
    val properties: PhotonPropertiesDto,
    val geometry: GeometryDto
)

@Serializable
data class PhotonPropertiesDto(
    @SerialName("osm_type")
    val osmType: String,
    @SerialName("osm_id")
    val osmId: Long,
    @SerialName("osm_key")
    val osmKey: String? = null,
    @SerialName("osm_value")
    val osmValue: String? = null,
    val type: String, // Unsure if this should be nullable
    @SerialName("postcode")
    val postCode: String? = null,
    @SerialName("housenumber")
    val houseNumber: String? = null,
    @SerialName("countrycode")
    val countryCode: String? = null, // For later: Change to enum class CountryCode
    val name: String? = null,
    val street: String? = null,
    val locality: String? = null,
    val district: String? = null,
    val city: String? = null,
    val country: String? = null,
    val extent: List<Double>? = null
)

@Serializable
data class GeometryDto(
    val coordinates: List<Double>,
    val type: String
)