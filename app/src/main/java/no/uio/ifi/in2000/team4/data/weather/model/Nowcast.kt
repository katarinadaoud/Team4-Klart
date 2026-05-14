package no.uio.ifi.in2000.team4.data.weather.model

import no.uio.ifi.in2000.team4.data.weather.dto.WeatherUnitDto
import java.time.Instant

data class Measurement(
    val amount: Double?,
    val unit: WeatherUnitDto? // Should this be own WeatherUnit class? Perhaps too much duplicate code?
)

data class Nowcast(
    val altitude: Double?,
    val updatedAt: Instant,
    val nextHour: NextHour,
    val currentCondition: CurrentCondition,
    val precipitationNext90Minutes: List<PrecipitationPoint>
)

data class NextHour(
    val weatherSymbol: WeatherSymbolCode,
    val precipitation: Measurement
)

data class PrecipitationPoint(
    val time: Instant,
    val rate: Double
)

data class CurrentCondition(
    val airTemperature: Measurement,
    val precipitationRate: Measurement,
    val relativeHumidity: Measurement,
    val windFromDirection: WindDirection?,
    val windSpeed: Measurement,
    val windSpeedOfGust: Measurement
)