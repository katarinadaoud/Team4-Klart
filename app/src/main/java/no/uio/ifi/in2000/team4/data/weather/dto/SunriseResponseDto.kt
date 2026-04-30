package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.Serializable

@Serializable
data class SunriseResponseDto(
    val type: String,
    val geometry: SunriseGeometry,
    val properties: SunriseProperties
)

@Serializable
data class SunriseGeometry(
    val type: String,
    val coordinates: List<Double>
)

@Serializable
data class SunriseProperties(
    val sunrise: CelestialEvent? = null,
    val sunset: CelestialEvent? = null,
    val solarnoon: CelestialEvent? = null,
    val solarmidnight: CelestialEvent? = null
)

@Serializable
data class CelestialEvent(
    val time: String? = null,
    val azimuth: Double? = null,
    val elevation: Double? = null,
    val visible: Boolean? = null
)
