package no.uio.ifi.in2000.team4.weather.data.repository

import no.uio.ifi.in2000.team4.weather.data.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.weather.data.datasource.NowcastDataSource
import no.uio.ifi.in2000.team4.weather.data.dto.ForecastEntryDto
import no.uio.ifi.in2000.team4.weather.data.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.weather.data.model.WeatherSymbolCode

class WeatherRepository(
    private val nowcastDataSource: NowcastDataSource = NowcastDataSource(),
    private val forecastDataSource: ForecastDataSource = ForecastDataSource()
) {

    suspend fun getCurrentWeather(): WeatherDataPoint? {
        val response = nowcastDataSource.getWeatherData() ?: return null

        //Iterating over the timeseries entries to get the correct data
        for (entry in response.properties.timeseries) {
            val mappedEntry = mapEntryToWeatherDataPoint(entry)
            if (mappedEntry != null) return mappedEntry
        }

        return null
    }

    suspend fun getLocationForecast(): List<WeatherDataPoint>? {
        val response = forecastDataSource.getLocationForecastData() ?: return null

        return response.properties.timeseries.mapNotNull { entry ->
            mapEntryToWeatherDataPoint(entry)
        }
    }

    private fun mapEntryToWeatherDataPoint(entry: ForecastEntryDto): WeatherDataPoint? {
        val details = entry.data.instant.details

        //Instant data for temperature, wind, etc.
        val temperature = details.airTemperature ?: return null
        val humidity = details.relativeHumidity ?: return null
        val windSpeed = details.windSpeed ?: return null
        val windDirectionDegrees = details.windFromDirection ?: return null

        //Fetching symbol code based on period
        val symbolCode = extractSymbolCode(entry) ?: return null

        //Return WeatherDataPoint with all the required data mapped
        return WeatherDataPoint(
            weathersymbol = WeatherSymbolCode.fromApi(symbolCode),
            time = entry.time,
            temperature = temperature,
            humidity = humidity,
            windSpeed = windSpeed,
            windDirection = toCompassDirection(windDirectionDegrees)
        )
    }

    // Correctly handle symbolCode extraction from different periods
    private fun extractSymbolCode(entry: ForecastEntryDto): String? {
        // Prioritize 1 hour forecast data first, then fall back to 6 and 12 hour forecasts
        entry.data.next1Hours?.summary?.symbolCode?.let { return it }

        entry.data.next6Hours?.summary?.symbolCode?.let { return it }
        entry.data.next12Hours?.summary?.symbolCode?.let { return it }

        return null
    }

    //Convert wind degrees to compass direction for presentation
    private fun toCompassDirection(degrees: Double): String {
        val normalized = ((degrees % 360) + 360) % 360
        val directions = listOf("N", "NØ", "Ø", "SØ", "S", "SV", "V", "NV")
        val index = ((normalized + 22.5) / 45.0).toInt() % directions.size
        return directions[index]
    }
}