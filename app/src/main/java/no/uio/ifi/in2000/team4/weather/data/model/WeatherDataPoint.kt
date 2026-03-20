package no.uio.ifi.in2000.team4.weather.data.model

data class WeatherDataPoint(
    val weathersymbol: WeatherSymbolCode,
    val time: String,
    val temperature: Double,
    val humidity: Double,
    val windSpeed: Double,
    val windDirection: String

)
