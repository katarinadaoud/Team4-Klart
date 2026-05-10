package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode

@Serializable
data class NowcastResponseDto(
    val type: String,
    val geometry: NowcastGeometryDto,
    val properties: NowcastPropertiesDto
)

@Serializable
data class NowcastGeometryDto(
    val type: String? = null,
    val coordinates: List<Double>? = null
)

@Serializable
data class NowcastPropertiesDto(
    val meta: NowcastMetaDto? = null,
    val timeseries: List<NowcastEntryDto>
)

@Serializable
data class NowcastMetaDto(
    @SerialName("updated_at")
    val updatedAt: String,
    val units: NowcastUnitsDto, // NowcastUnits is defined in UnitsDtos.kt

    @SerialName("radar_coverage")
    val radarCoverage: String? = null
)

@Serializable
data class NowcastEntryDto(
    val time: String,
    val data: NowcastDataDto
)

@Serializable
data class NowcastDataDto(
    val instant: NowcastInstantDto,

    @SerialName("next_1_hours")
    val next1hours: NowcastNext1HoursDto? = null
)

@Serializable
data class NowcastInstantDto(
    val details: NowcastDetailsDto
)

@Serializable
data class NowcastDetailsDto(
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
data class NowcastNext1HoursDto(
    val summary: NowcastSummaryDto,
    val details: NextHourNowcastDetailsDto
)

@Serializable
data class NowcastSummaryDto(
    @SerialName("symbol_code")
    val symbolCode: WeatherSymbolCode = WeatherSymbolCode.UNKNOWN
)

@Serializable
data class NextHourNowcastDetailsDto(
    @SerialName("precipitation_amount")
    val precipitationAmount: Double? = null
)