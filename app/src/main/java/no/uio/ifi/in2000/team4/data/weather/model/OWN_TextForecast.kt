package no.uio.ifi.in2000.team4.data.weather.model

import kotlinx.serialization.json.JsonElement
import java.time.Instant

data class TextForecastBundle(
    val language: String?,
    val publishedAt: Instant?,
    val forecasts: List<TextForecast>,
)

data class OWN_TextForecast(
    val areaLabel: String,
    val title: String,
    val body: String,
    val interval: ClosedRange<Instant>,
    val polygon: JsonElement,
)