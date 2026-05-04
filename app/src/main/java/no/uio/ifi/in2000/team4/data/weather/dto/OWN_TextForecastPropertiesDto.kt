package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class OWN_TextForecastResponseDto(
    val type: String? = null,
    val lang: String? = null,
    val lastChange: String? = null,
    val features: List<TextForecastFeatureDto> = emptyList()
)

@Serializable
data class OWN_TextForecastFeatureDto(
    val type: String? = null,

    val geometry: JsonElement,
    val properties: TextForecastPropertiesDto,

    @SerialName("when")
    val forecastWhen: TextForecastWhenDto? = null
)

@Serializable
data class OWN_TextForecastPropertiesDto(
    val area: String? = null,
    val name: String? = null,
    val text: String? = null,
    val title: String? = null
)

@Serializable
data class OWN_TextForecastWhenDto(
    val interval: List<String> = emptyList()
)
