package no.uio.ifi.in2000.team4.data.weather.repository

import no.uio.ifi.in2000.team4.data.weather.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.NowcastDataSource
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastEntry
import no.uio.ifi.in2000.team4.data.weather.model.PrecipitationPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.model.WindDirection
import no.uio.ifi.in2000.team4.core.model.Coordinates
import java.time.Instant

class WeatherRepository(
    private val nowcastDataSource: NowcastDataSource = NowcastDataSource(),
    private val forecastDataSource: ForecastDataSource = ForecastDataSource(),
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

    private fun mapEntryToWeatherDataPoint(entry: ForecastEntry): WeatherDataPoint? {
        val details = entry.data.instant.details
        val temperature = details.airTemperature ?: return null

        return WeatherDataPoint(
            weatherSymbol = extractSymbolCode(entry),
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
}