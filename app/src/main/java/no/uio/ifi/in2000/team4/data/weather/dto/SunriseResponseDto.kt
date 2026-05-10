package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SunriseResponseDto(
    val type: String,
    val geometry: SunriseGeometryDto,
    @SerialName("when")
    val time: SunriseTimeDto,
    val properties: SunrisePropertiesDto
)

@Serializable
data class SunriseGeometryDto(
    val type: String,
    val coordinates: List<Double>
)

@Serializable
data class SunriseTimeDto(
    val interval: List<String>
)

@Serializable
data class SunrisePropertiesDto(
    val body: String,
    val sunrise: CelestialEventDto? = null,
    val sunset: CelestialEventDto? = null,
    val solarnoon: CelestialEventDto? = null,
    val solarmidnight: CelestialEventDto? = null,

    val moonrise: CelestialEventDto? = null,
    val moonset: CelestialEventDto? = null,
    @SerialName("high_moon")
    val highMoon: CelestialEventDto? = null,
    @SerialName("low_moon")
    val lowMoon: CelestialEventDto? = null,
    val moonphase: Double? = null
)

@Serializable
data class CelestialEventDto(
    val time: String? = null,
    val azimuth: Double? = null,
    @SerialName("disc_centre_elevation")
    val elevation: Double? = null,
    val visible: Boolean? = null
)
