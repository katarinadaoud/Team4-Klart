package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode

@Serializable
data class ForecastResponseDto(
    val type: String? = null,
    val geometry: ForecastGeometryDto? = null,
    val properties: ForecastPropertiesDto
)

@Serializable
data class ForecastGeometryDto(
    val type: String? = null,
    val coordinates: List<Double>? = null
)

@Serializable
data class ForecastPropertiesDto(
    val meta: ForecastMetaDto? = null,
    val timeseries: List<ForecastEntryDto>
)

@Serializable
data class ForecastMetaDto(
    @SerialName("updated_at")
    val updatedAt: String? = null,

    val units: ForecastUnitsDto // ForecastUnits is defined in UnitsDtos.kt
)

@Serializable
data class ForecastEntryDto(
    val time: String,
    val data: ForecastDataDto
)

@Serializable
data class ForecastDataDto(
    val instant: ForecastInstantDto,

    @SerialName("next_1_hours")
    val next1Hours: NextNHoursDto? = null,

    @SerialName("next_6_hours")
    val next6Hours: NextNHoursDto? = null,

    @SerialName("next_12_hours")
    val next12Hours: NextNHoursDto? = null
)

@Serializable
data class ForecastInstantDto(
    val details: ForecastInstantDetailsDto
)

// TODO: Vurdere å ta den ut i egen fil?
@Serializable
data class ForecastInstantDetailsDto(
    @SerialName("air_pressure_at_sea_level")
    val airPressureAtSeaLevel: Double? = null,

    @SerialName("air_temperature")
    val airTemperature: Double? = null,

    @SerialName("air_temperature_percentile_10")
    val airTemperaturePercentile10: Double? = null,

    @SerialName("air_temperature_percentile_90")
    val airTemperaturePercentile90: Double? = null,

    @SerialName("cloud_area_fraction")
    val cloudAreaFraction: Double? = null,

    @SerialName("cloud_area_fraction_high")
    val cloudAreaFractionHigh: Double? = null,

    @SerialName("cloud_area_fraction_low")
    val cloudAreaFractionLow: Double? = null,

    @SerialName("cloud_area_fraction_medium")
    val cloudAreaFractionMedium: Double? = null,

    @SerialName("dew_point_temperature")
    val dewPointTemperature: Double? = null,

    @SerialName("fog_area_fraction")
    val fogAreaFraction: Double? = null,

    @SerialName("relative_humidity")
    val relativeHumidity: Double? = null,

    @SerialName("ultraviolet_index_clear_sky")
    val ultravioletIndexClearSky: Double? = null,

    @SerialName("wind_from_direction")
    val windFromDirection: Double? = null,

    @SerialName("wind_speed")
    val windSpeed: Double? = null,

    @SerialName("wind_speed_of_gust")
    val windSpeedOfGust: Double? = null,

    @SerialName("wind_speed_percentile_10")
    val windSpeedPercentile10: Double? = null,

    @SerialName("wind_speed_percentile_90")
    val windSpeedPercentile90: Double? = null
)

@Serializable
data class NextNHoursDto(
    val summary: NextNHoursSummaryDto,
    val details: NextNHoursDetailDto
)

@Serializable
data class NextNHoursSummaryDto(
    @SerialName("symbol_code")
    val symbolCode: WeatherSymbolCode? = WeatherSymbolCode.UNKNOWN, // Skal det være '?' her

    @SerialName("symbol_confidence") // Only in next 12 Hours
    val symbolConfidence: String? = null // TODO: Sjekke ut dokumentasjon for hva alternativene kan være
)

@Serializable
data class NextNHoursDetailDto(
    @SerialName("air_temperature_max")
    val airTemperatureMax: Double? = null,

    @SerialName("air_temperature_min")
    val airTemperatureMin: Double? = null,

    @SerialName("precipitation_amount")
    val precipitationAmount: Double? = null,

    @SerialName("precipitation_amount_max")
    val precipitationAmountMax: Double? = null,

    @SerialName("precipitation_amount_min")
    val precipitationAmountMin: Double? = null,

    @SerialName("probability_of_precipitation")
    val probabilityOfPrecipitation: Double? = null,

    @SerialName("probability_of_thunder")
    val probabilityOfThunder: Double? = null
)