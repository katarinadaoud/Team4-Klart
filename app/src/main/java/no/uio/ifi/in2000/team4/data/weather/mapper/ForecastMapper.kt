package no.uio.ifi.in2000.team4.data.weather.mapper

import no.uio.ifi.in2000.team4.core.utils.toInstantOrNull
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastUnitsDto
import no.uio.ifi.in2000.team4.data.weather.dto.NextNHoursDto
import no.uio.ifi.in2000.team4.data.weather.model.CloudDetails
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.model.ForecastInstant
import no.uio.ifi.in2000.team4.data.weather.model.ForecastInterval
import no.uio.ifi.in2000.team4.data.weather.model.ForecastTimeStep
import no.uio.ifi.in2000.team4.data.weather.model.Measurement
import no.uio.ifi.in2000.team4.data.weather.model.Percentiles
import no.uio.ifi.in2000.team4.data.weather.model.PrecipitationDetails
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.model.WindDetails
import no.uio.ifi.in2000.team4.data.weather.model.WindDirection
import java.time.Instant

fun ForecastResponseDto.toDomain(): Forecast? {
    val meta = properties.meta ?: return null
    val units = meta.units
    val updatedAt = meta.updatedAt.toInstantOrNull()

    if (properties.timeseries.isEmpty()) return null

    val steps = properties.timeseries.map { entry ->
        val data = entry.data
        val instantDetails = data.instant.details
        val time = entry.time.toInstantOrNull()

        val windDetails = WindDetails(
            speed = Measurement(instantDetails.windSpeed, units.windSpeed),
            direction = instantDetails.windFromDirection?.let(WindDirection::fromDegrees),
            gust = Measurement(instantDetails.windSpeedOfGust, units.windSpeedOfGust),
            percentiles = Percentiles(
                Measurement(instantDetails.windSpeedPercentile10, units.windSpeedPercentile10),
                Measurement(instantDetails.windSpeedPercentile90, units.windSpeedPercentile90)
            )
        )

        val cloudDetails = CloudDetails(
            areaFraction = Measurement(instantDetails.cloudAreaFraction, units.cloudAreaFraction),
            highFraction = Measurement(
                instantDetails.cloudAreaFractionHigh, units.cloudAreaFractionHigh
            ),
            mediumFraction = Measurement(
                instantDetails.cloudAreaFractionMedium, units.cloudAreaFractionMedium
            ),
            lowFraction = Measurement(
                instantDetails.cloudAreaFractionLow, units.cloudAreaFractionLow
            )
        )

        val forecastInstant = ForecastInstant(
            airTemperature = Measurement(instantDetails.airTemperature, units.airTemperature),
            airTemperaturePercentiles = Percentiles(
                Measurement(
                    instantDetails.airTemperaturePercentile10,
                    units.airTemperaturePercentile10
                ),
                Measurement(
                    instantDetails.airTemperaturePercentile90,
                    units.airTemperaturePercentile90
                )
            ),
            airPressureAtSeaLevel = Measurement(
                instantDetails.airPressureAtSeaLevel, units.airPressureAtSeaLevel
            ),
            humidity = Measurement(instantDetails.relativeHumidity, units.relativeHumidity),
            dewPoint = Measurement(instantDetails.dewPointTemperature, units.dewPointTemperature),
            clouds = cloudDetails,
            fogFraction = Measurement(instantDetails.fogAreaFraction, units.fogAreaFraction),
            wind = windDetails,
            ultravioletIndex = instantDetails.ultravioletIndexClearSky
        )

        ForecastTimeStep(
            time = time,
            instant = forecastInstant,
            next1Hour = data.next1Hours?.mapToInterval(units),
            next6Hour = data.next6Hours?.mapToInterval(units),
            next12Hour = data.next12Hours?.mapToInterval(units)
        )
    }

    return Forecast(
        updatedAt = updatedAt,
        expiresAt = Instant.now(), // FIXME: Tmp. solution
        timeStep = steps
    )
}

private fun NextNHoursDto.mapToInterval(units: ForecastUnitsDto): ForecastInterval {
    return ForecastInterval(
        symbolCode = summary.symbolCode ?: WeatherSymbolCode.UNKNOWN,
        symbolConfidence = summary.symbolConfidence,
        precipitation = PrecipitationDetails(
            amount = Measurement(details.precipitationAmount, units.precipitationAmount),
            minAmount = Measurement(details.precipitationAmountMin, units.precipitationAmountMin),
            maxAmount = Measurement(details.precipitationAmountMax, units.precipitationAmountMax),
            probability = Measurement(
                details.probabilityOfPrecipitation,
                units.probabilityOfPrecipitation
            )
        ),
        probabilityOfThunder = Measurement(details.probabilityOfThunder, units.probabilityOfThunder),
        temperatureMin = Measurement(details.airTemperatureMin, units.airTemperatureMin),
        temperatureMax = Measurement(details.airTemperatureMax, units.airTemperatureMax)
    )
}
