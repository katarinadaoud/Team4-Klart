package no.uio.ifi.in2000.team4.data.weather.model

import kotlinx.serialization.Serializable


@Serializable
data class TextForecast(
    val title: String,
    val text: String,
    val valid: Timespan,
)

@Serializable
data class Timespan(
    val from: String,
    val to: String?,
)