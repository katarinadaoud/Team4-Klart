package no.uio.ifi.in2000.team4.weather.data.dto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocationForecastResponse(
    val properties: LocationForecastProps
)

@Serializable
data class LocationForecastProps(
    val timeseries: List<LocationForecastEntry>
)

@Serializable
data class LocationForecastEntry(
    val time: String,
    val data: LocationForecastData
)

@Serializable
data class LocationForecastData(
    val instant: LocationForecastInstant,
    @SerialName("next_1_hours")
    val next1Hours: LocationForecastPeriod? = null,
    @SerialName("next_6_hours")
    val next6Hours: LocationForecastPeriod? = null,
    @SerialName("next_12_hours")
    val next12Hours: LocationForecastPeriod? = null
)


@Serializable
data class LocationForecastInstant(
    val details: LocationForecastDetails
)

@Serializable
data class LocationForecastDetails(
    val air_temperature: Double
)

@Serializable
data class LocationForecastPeriod(
    val summary: LocationForecastSummary
)

@Serializable
data class LocationForecastSummary(
    val symbol_code: String
)