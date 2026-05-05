package no.uio.ifi.in2000.team4.data.weather.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NowcastUnitsDto(
    @SerialName("air_temperature")
    val airTemperature: WeatherUnitDto,

    @SerialName("precipitation_amount")
    val precipitationAmount: WeatherUnitDto,

    @SerialName("precipitation_rate")
    val precipitationRate: WeatherUnitDto,

    @SerialName("relative_humidity")
    val relativeHumidity: WeatherUnitDto,

    @SerialName("wind_from_direction")
    val windFromDirection: WeatherUnitDto,

    @SerialName("wind_speed")
    val windSpeed: WeatherUnitDto,

    @SerialName("wind_speed_of_gust")
    val windSpeedOfGust: WeatherUnitDto
)

@Serializable
data class ForecastUnitsDto(
    @SerialName("air_pressure_at_sea_level")
    val airPressureAtSeaLevel: WeatherUnitDto,

    @SerialName("air_temperature")
    val airTemperature: WeatherUnitDto,

    @SerialName("air_temperature_max")
    val airTemperatureMax: WeatherUnitDto? = null,

    @SerialName("air_temperature_min")
    val airTemperatureMin: WeatherUnitDto? = null,

    @SerialName("air_temperature_percentile_10")
    val airTemperaturePercentile10: WeatherUnitDto? = null,

    @SerialName("air_temperature_percentile_90")
    val airTemperaturePercentile90: WeatherUnitDto? = null,

    @SerialName("cloud_area_fraction")
    val cloudAreaFraction: WeatherUnitDto,

    @SerialName("cloud_area_fraction_high")
    val cloudAreaFractionHigh: WeatherUnitDto? = null,

    @SerialName("cloud_area_fraction_low")
    val cloudAreaFractionLow: WeatherUnitDto? = null,

    @SerialName("cloud_area_fraction_medium")
    val cloudAreaFractionMedium: WeatherUnitDto? = null,

    @SerialName("dew_point_temperature")
    val dewPointTemperature: WeatherUnitDto? = null,

    @SerialName("fog_area_fraction")
    val fogAreaFraction: WeatherUnitDto? = null,

    @SerialName("precipitation_amount")
    val precipitationAmount: WeatherUnitDto,

    @SerialName("precipitation_amount_max")
    val precipitationAmountMax: WeatherUnitDto? = null,

    @SerialName("precipitation_amount_min")
    val precipitationAmountMin: WeatherUnitDto? = null,

    @SerialName("probability_of_precipitation")
    val probabilityOfPrecipitation: WeatherUnitDto? = null,

    @SerialName("probability_of_thunder")
    val probabilityOfThunder: WeatherUnitDto? = null,

    @SerialName("relative_humidity")
    val relativeHumidity: WeatherUnitDto,

    @SerialName("ultraviolet_index_clear_sky")
    val ultravioletIndexClearSky: WeatherUnitDto? = null,

    @SerialName("wind_from_direction")
    val windFromDirection: WeatherUnitDto,

    @SerialName("wind_speed")
    val windSpeed: WeatherUnitDto,

    @SerialName("wind_speed_of_gust")
    val windSpeedOfGust: WeatherUnitDto? = null,

    @SerialName("wind_speed_percentile_10")
    val windSpeedPercentile10: WeatherUnitDto? = null,

    @SerialName("wind_speed_percentile_90")
    val windSpeedPercentile90: WeatherUnitDto? = null
)

@Serializable
enum class WeatherUnitDto {
    @SerialName("celsius")
    CELSIUS,

    @SerialName("hPa")
    HECTOPASCAL,

    @SerialName("mm")
    MILLIMETER,

    @SerialName("mm/h")
    MILLIMETER_PER_HOUR,

    @SerialName("%")
    PERCENT,

    @SerialName("degrees")
    DEGREES,

    @SerialName("m/s")
    METER_PER_SECOND,

    @SerialName("1")
    DIMENSIONLESS
}