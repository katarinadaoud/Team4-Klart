package no.uio.ifi.in2000.team4.data.weather.mapper

import no.uio.ifi.in2000.team4.core.utils.toInstantOrNull
import no.uio.ifi.in2000.team4.data.weather.dto.NowcastResponseDto
import no.uio.ifi.in2000.team4.data.weather.model.CurrentCondition
import no.uio.ifi.in2000.team4.data.weather.model.Measurement
import no.uio.ifi.in2000.team4.data.weather.model.NextHour
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.model.NowcastPrecipitation
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.model.WindDirection
import java.time.Instant

fun NowcastResponseDto.toDomain(): Nowcast? {
    val meta = properties.meta ?: return null
    val units = meta.units
    val updatedAt = meta.updatedAt.toInstantOrNull() ?: return null

    if (properties.timeseries.isEmpty()) return null

    val altitudeFromResponse = geometry.coordinates?.get(2)

    val now = properties.timeseries.first()

    val currentDetails = now.data.instant.details
    val currentCondition = CurrentCondition(
        airTemperature = Measurement(currentDetails.airTemperature, units.airTemperature),
        precipitationRate = Measurement(currentDetails.precipitationRate, units.precipitationRate),
        relativeHumidity = Measurement(currentDetails.relativeHumidity, units.relativeHumidity),
        windFromDirection = currentDetails.windFromDirection?.let(WindDirection::fromDegrees),
        windSpeed = Measurement(currentDetails.windSpeed, units.windSpeed),
        windSpeedOfGust = Measurement(currentDetails.windSpeedOfGust, units.windSpeedOfGust)
    )

    val next1Hour = now.data.next1hours
    val nextHour = NextHour(
        weatherSymbol = next1Hour?.summary?.symbolCode ?: WeatherSymbolCode.UNKNOWN,
        precipitation = Measurement(next1Hour?.details?.precipitationAmount ?: 0.0, units.precipitationAmount)
    )

    // Fetches precipitationPoints from current time + 5 min.
    // To include first 5 min: change drop(1) to drop(0)
    val precipitationPoints = properties.timeseries.drop(1).mapNotNull { entry ->
        val precipitationRate = entry.data.instant.details.precipitationRate
        precipitationRate?.let {
            NowcastPrecipitation(
                time = Instant.parse(entry.time),
                measurement = Measurement(precipitationRate, units.precipitationRate)
            )
        }
    }

    return Nowcast(
        altitude = altitudeFromResponse ?: 0.0,
        updatedAt = updatedAt,
//        expiresAt = // TODO: Add expires after adding header to datasource response
        nextHour = nextHour,
        currentCondition = currentCondition,
        precipitationNext90Minutes = precipitationPoints,
    )
}