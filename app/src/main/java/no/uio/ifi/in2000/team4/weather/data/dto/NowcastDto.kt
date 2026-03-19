package no.uio.ifi.in2000.team4.weather.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NowcastResponse(
    val properties: NowcastProps
)

@Serializable
data class NowcastProps(
    val timeseries: List<NowcastEntry>
)

@Serializable
data class NowcastEntry(
    val time: String,
    val data: NowcastData
)

@Serializable
data class NowcastData(
    val instant: NowcastInstant, // Hent temperatur
    @SerialName("next_1_hours")
    val next1Hours: NowcastNext1Hours? = null // Hent værtilstand
)

@Serializable
data class NowcastInstant(
    val details: NowcastDetails
)

@Serializable
data class NowcastDetails(
    val air_temperature: Double // Temperatur
)

@Serializable
data class NowcastNext1Hours(
    val summary: NowcastSummary
)

@Serializable
data class NowcastSummary(
    val symbol_code: String // Værtilstand (symbolkode)
)