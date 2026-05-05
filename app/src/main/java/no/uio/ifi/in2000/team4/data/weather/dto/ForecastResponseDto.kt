package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode

@Serializable
data class ForecastResponseDto(
    val type: String? = null,
    val geometry: ForecastGeometry? = null,
    val properties: ForecastProperties
)

@Serializable
data class ForecastGeometry(
    val type: String? = null,
    val coordinates: List<Double>? = null
)

@Serializable
data class ForecastProperties(
    val meta: ForecastMeta? = null,
    val timeseries: List<ForecastEntry>
)

@Serializable
data class ForecastMeta(
    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("radar_coverage")
    val radarCoverage: String? = null
)

@Serializable
data class ForecastEntry(
    val time: String,
    val data: ForecastData
)

@Serializable
data class ForecastData(
    val instant: ForecastInstant,

    @SerialName("next_1_hours")
    val next1Hours: ForecastPeriod? = null,

    @SerialName("next_6_hours")
    val next6Hours: ForecastPeriod? = null,

    @SerialName("next_12_hours")
    val next12Hours: ForecastPeriod? = null
)

@Serializable
data class ForecastInstant(
    val details: ForecastDetails
)

@Serializable
data class ForecastDetails(
    @SerialName("air_temperature")
    val airTemperature: Double? = null,

    @SerialName("relative_humidity")
    val relativeHumidity: Double? = null,

    @SerialName("wind_from_direction")
    val windFromDirection: Double? = null,

    @SerialName("wind_speed")
    val windSpeed: Double? = null,

    @SerialName("wind_speed_of_gust")
    val windSpeedOfGust: Double? = null,

    @SerialName("precipitation_rate")
    val precipitationRate: Double? = null
)

@Serializable
data class ForecastPeriod(
    val summary: ForecastSummary? = null
)

@Serializable
data class ForecastSummary(
    @SerialName("symbol_code")
    val symbolCode: WeatherSymbolCode? = null
)