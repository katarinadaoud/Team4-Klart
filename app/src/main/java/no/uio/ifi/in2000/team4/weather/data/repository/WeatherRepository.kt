package no.uio.ifi.in2000.team4.weather.data.repository

import no.uio.ifi.in2000.team4.weather.data.datasource.getLocationForecastData
import no.uio.ifi.in2000.team4.weather.data.datasource.getWeatherData
import no.uio.ifi.in2000.team4.weather.data.dto.LocationForecastEntry
import no.uio.ifi.in2000.team4.weather.data.dto.LocationForecastResponse
import no.uio.ifi.in2000.team4.weather.data.dto.NowcastResponse
import no.uio.ifi.in2000.team4.weather.data.model.CurrentWeather
import no.uio.ifi.in2000.team4.weather.data.model.ForecastItem
import no.uio.ifi.in2000.team4.weather.data.model.WeatherCondition

class WeatherRepository {
    suspend fun getWeather(): CurrentWeather? {
        val response = getWeatherData() ?: return null
        return mapNowcastToCurrentWeather(response)
    }

    suspend fun getLocationForecast(): List<ForecastItem>? {
        val response = getLocationForecastData() ?: return null
        return mapLocationForecastToForecastItems(response)
    }
    private fun mapNowcastToCurrentWeather(response: NowcastResponse): CurrentWeather? {
        val firstEntry = response.properties.timeseries.firstOrNull() ?: return null
        val temperature = firstEntry.data.instant.details.air_temperature
        val symbol = firstEntry.data.next1Hours?.summary?.symbol_code ?: return null
        val weatherCondition = mapSymbolCodeToWeatherCondition(symbol)
        val time = firstEntry.time

        return CurrentWeather(
            time = time,
            currentWeatherSymbol = weatherCondition,
            currentTemperature = temperature
        )
    }

    private fun mapLocationForecastToForecastItems(response: LocationForecastResponse): List<ForecastItem> {
        return response.properties.timeseries.mapNotNull { entry ->
            val temperature = entry.data.instant.details.air_temperature

            val symbolCode = extractSymbolCode(entry) ?: return@mapNotNull null
            val weatherCondition = mapSymbolCodeToWeatherCondition(symbolCode)

            ForecastItem(
                time = entry.time,
                temperature = temperature,
                weatherSymbol = weatherCondition
            )
        }
    }

    // Extract the symbol code with fallback for missing next1Hours
    private fun extractSymbolCode(entry: LocationForecastEntry): String? {
        entry.data.next1Hours?.summary?.symbol_code?.let { return it }
        entry.data.next6Hours?.summary?.symbol_code?.let { return it }
        entry.data.next12Hours?.summary?.symbol_code?.let { return it }
        return null
    }

    fun mapSymbolCodeToWeatherCondition(symbolCode: String): WeatherCondition {
        return when {
            symbolCode.contains("clearsky") || symbolCode.contains("fair") -> WeatherCondition.CLEARSKY
            symbolCode.contains("partlycloudy") -> WeatherCondition.PARTLY_CLOUDY
            symbolCode.contains("cloudy") -> WeatherCondition.CLOUDY
            symbolCode.contains("fog") -> WeatherCondition.FOG
            symbolCode.contains("lightrain") || symbolCode.contains("rain") || symbolCode.contains("rainshowers") -> WeatherCondition.RAIN
            symbolCode.contains("snow") -> WeatherCondition.SNOW
            else -> {
                println("Unexpected symbol code: $symbolCode")
                WeatherCondition.CLOUDY
            }
        }
    }
        }
