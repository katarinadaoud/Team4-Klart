package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode

@Serializable
data class NowcastResponseDto(
    val type: String,
    val geometry: NowcastGeometry,
    val properties: NowcastProperties
)

@Serializable
data class NowcastGeometry(
    val type: String? = null,
    val coordinates: List<Double>? = null
)

@Serializable
data class NowcastProperties(
    val meta: NowcastMeta? = null,
    val timeseries: List<NowcastEntry>
)

@Serializable
data class NowcastMeta(
    @SerialName("updated_at")
    val updatedAt: String,
    val units: NowcastUnits,

    @SerialName("radar_coverage")
    val radarCoverage: String? = null
)

// TODO: Create enums for units
@Serializable
data class NowcastUnits(
    @SerialName("air_temperature")
    val airTemperature: String,

    @SerialName("precipitation_amount")
    val precipitationAmount: String,

    @SerialName("precipitation_rate")
    val precipitationRate: String,

    @SerialName("relative_humidity")
    val relativeHumidity: String,

    @SerialName("wind_from_direction")
    val windFromDirection: String,

    @SerialName("wind_speed")
    val windSpeed: String,

    @SerialName("wind_speed_of_gust")
    val windSpeedOfGust: String
)

@Serializable
data class NowcastEntry(
    val time: String,
    val data: NowcastData
)

@Serializable
data class NowcastData(
    val instant: NowcastInstant,

    @SerialName("next_1_hours")
    val next1hours: NowcastNext1Hours? = null
)

@Serializable
data class NowcastInstant(
    val details: NowcastDetails
)

@Serializable
data class NowcastDetails(
    @SerialName("air_temperature")
    val airTemperature: Double? = null,

    @SerialName("precipitation_rate")
    val precipitationRate: Double? = null,

    @SerialName("relative_humidity")
    val relativeHumidity: Double? = null,

    @SerialName("wind_from_direction")
    val windFromDirection: Double? = null,

    @SerialName("wind_speed")
    val windSpeed: Double? = null,

    @SerialName("wind_speed_of_gust")
    val windSpeedOfGust: Double? = null
)

@Serializable
data class NowcastNext1Hours(
    val summary: NowcastSummary,
    val details: NextHourNowcastDetails
)

@Serializable
data class NowcastSummary(
    @SerialName("symbol_code")
    val symbolCode: WeatherSymbolCode = WeatherSymbolCode.UNKNOWN
)

@Serializable
data class NextHourNowcastDetails(
    @SerialName("precipitation_amount")
    val precipitationAmount: Double? = null
)