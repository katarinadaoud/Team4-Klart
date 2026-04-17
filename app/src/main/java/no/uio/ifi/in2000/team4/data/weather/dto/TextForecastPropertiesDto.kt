package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TextForecastPropertiesDto(
    val area: String,
    val text: String,
    val title: String,

    @SerialName("when")
    val forecastWhen: Interval
)


@Serializable
data class Interval(
    val interval: List<String>
)