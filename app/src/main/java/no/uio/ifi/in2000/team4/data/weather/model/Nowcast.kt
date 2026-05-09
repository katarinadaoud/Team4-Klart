package no.uio.ifi.in2000.team4.data.weather.model

import no.uio.ifi.in2000.team4.data.weather.dto.WeatherUnitDto
import java.time.Instant

data class Measurement(
    val amount: Double?,
    val unit: WeatherUnitDto? // Should this be own WeatherUnit class? Perhaps too much duplicate code?
)
data class Nowcast(
    val altitude: Double?,
    override val updatedAt: Instant,
//    override val expiresAt: Instant, TODO: Comment out when retrun type in WeatherDatasource is changed toApiResonse
    val nextHour: NextHour,
    val currentCondition: CurrentCondition,
    val precipitationNext90Minutes: List<NowcastPrecipitation>
): Cachable

data class NextHour(
    val weatherSymbol: WeatherSymbolCode,
    val precipitation: Measurement
)

data class NowcastPrecipitation(
    val time: Instant,
    val measurement: Measurement
)

data class CurrentCondition(
//    val time: Instant,
    val airTemperature: Measurement,
    val precipitationRate: Measurement,
    val relativeHumidity: Measurement,
    val windFromDirection: WindDirection?,
    val windSpeed: Measurement,
    val windSpeedOfGust: Measurement
)