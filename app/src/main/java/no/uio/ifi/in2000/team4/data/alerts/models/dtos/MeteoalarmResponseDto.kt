package no.uio.ifi.in2000.team4.data.alerts.models.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MeteoalarmResponseDto(
    val type: String,
    val features: List<AlertFeatureDto>
)

@Serializable
data class AlertFeatureDto(
    @SerialName("id")
    val uuid: String,
    val links: List<AlertLinksDto>,
    val type: String,
    val geometry: GeoJsonGeometry? = null,
)

@Serializable
data class AlertLinksDto(
    val type: String,
    val rel: String,
    val href: String
)