package no.uio.ifi.in2000.team4.data.uv.dtos

import kotlinx.serialization.Serializable

@Serializable
data class UvForecastRequest(
    val locations: List<UvLocationRequest>
)

@Serializable
data class UvLocationRequest(
    val latitude: Double,
    val longitude: Double
)
