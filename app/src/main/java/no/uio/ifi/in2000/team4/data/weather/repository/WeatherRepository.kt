package no.uio.ifi.in2000.team4.data.weather.repository

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.NowcastDataSource
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastEntry
import no.uio.ifi.in2000.team4.data.weather.model.PrecipitationPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.model.WindDirection
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

class WeatherRepository @Inject constructor(
    private val nowcastDataSource: NowcastDataSource, /*= NowcastDataSource()*/
    private val forecastDataSource: ForecastDataSource, /* = ForecastDataSource()*/
) {

    suspend fun getCurrentWeather(
        coordinates: Coordinates
    ): WeatherDataPoint? {
        val response = nowcastDataSource.getWeatherData(coordinates) ?: return null

        return response.properties.timeseries
            .asSequence()
            .mapNotNull(::mapEntryToWeatherDataPoint)
            .firstOrNull { it.weatherSymbol != null }
    }

    suspend fun getNowcastPrecipitation(
        coordinates: Coordinates
    ): List<PrecipitationPoint> {
        val response = nowcastDataSource.getWeatherData(coordinates) ?: return emptyList()

        return response.properties.timeseries.mapNotNull { entry ->
            val rate = entry.data.instant.details.precipitationRate ?: return@mapNotNull null
            PrecipitationPoint(
                time = Instant.parse(entry.time),
                rate = rate
            )
        }
    }

    suspend fun getLocationForecast(
        coordinates: Coordinates
    ): List<WeatherDataPoint> {
        val response = forecastDataSource.getLocationForecastData(coordinates)
            ?: return emptyList()

        return response.properties.timeseries
            .mapNotNull(::mapEntryToWeatherDataPoint)
    }

    // note to anderfm. Reconsider placement in INT-173
    @Serializable
    data class Tmp(
        @SerialName("when")
        val intervalWhen: Interval
    )

    @Serializable
    data class Interval(
        val interval: List<String>
    )

    suspend fun getForecast(coordinates: Coordinates): List<WeatherDataPoint> {
        return getLocationForecast(coordinates)
    }

    private fun mapEntryToWeatherDataPoint(entry: ForecastEntry): WeatherDataPoint? {
        val details = entry.data.instant.details
        val temperature = details.airTemperature ?: return null

        return WeatherDataPoint(
            weatherSymbol = entry.data.next1Hours?.summary?.symbolCode,
            weatherSymbol6h = entry.data.next6Hours?.summary?.symbolCode, // <-- Map the 6h symbol
            weatherSymbol12h = entry.data.next12Hours?.summary?.symbolCode,
            time = entry.time,
            temperature = temperature,
            humidity = details.relativeHumidity,
            windSpeed = details.windSpeed,
            windDirection = details.windFromDirection?.let(WindDirection::fromDegrees)
        )
    }

    private fun extractSymbolCode(entry: ForecastEntry): WeatherSymbolCode? {
        return entry.data.next1Hours?.summary?.symbolCode
            ?: entry.data.next6Hours?.summary?.symbolCode
            ?: entry.data.next12Hours?.summary?.symbolCode
    }

    suspend fun get24HourForecast(
        coordinates: Coordinates,
        referenceTime: Instant
    ): List<WeatherDataPoint> {
        val response = forecastDataSource.getLocationForecastData(coordinates)
            ?: return emptyList()
        val endOfWindow = referenceTime.plus(Duration.ofHours(24))

        return response.properties.timeseries
            .mapNotNull(::mapEntryToWeatherDataPoint)
            .filter { Instant.parse(it.time).isBefore(endOfWindow) }
    }
}


