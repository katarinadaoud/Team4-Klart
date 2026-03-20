package no.uio.ifi.in2000.team4.weather.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastResponseDto(
    val type: String? = null,
    val geometry: ForecastGeometryDto? = null,
    val properties: ForecastPropertiesDto
)

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastGeometryDto(
    val type: String? = null,
    val coordinates: List<Double>? = null
)

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastPropertiesDto(
    val meta: ForecastMetaDto? = null,
    val timeseries: List<ForecastEntryDto>
)

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastMetaDto(
    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("radar_coverage")
    val radarCoverage: String? = null
)

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastEntryDto(
    val time: String,
    val data: ForecastDataDto
)

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastDataDto(
    val instant: ForecastInstantDto,

    @SerialName("next_1_hours")
    val next1Hours: ForecastPeriodDto? = null,

    @SerialName("next_6_hours")
    val next6Hours: ForecastPeriodDto? = null,

    @SerialName("next_12_hours")
    val next12Hours: ForecastPeriodDto? = null
)

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastInstantDto(
    val details: ForecastDetailsDto
)

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastDetailsDto(
    @SerialName("air_temperature")
    val airTemperature: Double? = null,

    @SerialName("relative_humidity")
    val relativeHumidity: Double? = null,

    @SerialName("wind_from_direction")
    val windFromDirection: Double? = null,

    @SerialName("wind_speed")
    val windSpeed: Double? = null,

    @SerialName("wind_speed_of_gust")
    val windSpeedOfGust: Double? = null
)

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastPeriodDto(
    val summary: ForecastSummaryDto? = null
)

@JsonIgnoreUnknownKeys
@Serializable
data class ForecastSummaryDto(
    @SerialName("symbol_code")
    val symbolCode: String
)