package no.uio.ifi.in2000.team4.data.weather.repository

import no.uio.ifi.in2000.team4.data.weather.datasource.LocationDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.NowcastDataSource
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastEntry
import no.uio.ifi.in2000.team4.data.weather.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherLocationRequest
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.model.WindDirection

class WeatherRepository(
    private val nowcastDataSource: NowcastDataSource = NowcastDataSource(),
    private val forecastDataSource: ForecastDataSource = ForecastDataSource(),
    private val locationDataSource: LocationDataSource
) {

    suspend fun getCurrentWeather(
        locationRequest: WeatherLocationRequest
    ): WeatherDataPoint? {
        val coordinates = resolveCoordinates(locationRequest) ?: return null
        val response = nowcastDataSource.getWeatherData(coordinates)

        return response.properties.timeseries
            .asSequence()
            .mapNotNull(::mapEntryToWeatherDataPoint)
            .firstOrNull { it.weatherSymbol != null }
    }

    suspend fun getLocationForecast(
        locationRequest: WeatherLocationRequest
    ): List<WeatherDataPoint> {
        val coordinates = resolveCoordinates(locationRequest) ?: return emptyList()
        val response = forecastDataSource.getLocationForecastData(coordinates)

        return response.properties.timeseries
            .mapNotNull(::mapEntryToWeatherDataPoint)
    }

    private suspend fun resolveCoordinates(
        locationRequest: WeatherLocationRequest
    ): Coordinates? {
        return if (locationRequest.useCurrentLocation) {
            locationDataSource.getCurrentLocation()
                ?: locationDataSource.getLastLocation()
                ?: locationRequest.selectedCoordinates
        } else {
            locationRequest.selectedCoordinates
        }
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