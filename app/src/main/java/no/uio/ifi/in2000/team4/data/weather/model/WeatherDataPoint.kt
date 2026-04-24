// team4/data/weather/model/WeatherDataPoint.kt
package no.uio.ifi.in2000.team4.data.weather.model

data class WeatherDataPoint(
    val weatherSymbol: WeatherSymbolCode?,
    val weatherSymbol6h: WeatherSymbolCode?,
    val weatherSymbol12h: WeatherSymbolCode?,
    val time: String,
    val temperature: Double,
    val humidity: Double?,
    val windSpeed: Double?,
    val windDirection: WindDirection?
)