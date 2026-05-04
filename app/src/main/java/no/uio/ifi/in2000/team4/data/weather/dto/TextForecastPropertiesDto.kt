package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class TextForecastResponseDto(
    val type: String? = null,
    val features: List<TextForecastFeatureDto> = emptyList()
)

@Serializable
data class TextForecastFeatureDto(
    val type: String? = null,
    // Kept as a generic JSON element so MapLibre can ingest it as a string later
    val geometry: JsonElement,
    val properties: TextForecastPropertiesDto,
    // Catches the GeoJSON-T time attribute outside the properties block
    @SerialName("when")
    val forecastWhen: TextForecastWhenDto? = null
)

@Serializable
data class TextForecastPropertiesDto(
    val area: String? = null,
    val name: String? = null,
    val text: String? = null
)

@Serializable
data class TextForecastWhenDto(
    val interval: List<String> = emptyList()
)