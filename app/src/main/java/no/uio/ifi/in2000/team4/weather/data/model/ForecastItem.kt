package no.uio.ifi.in2000.team4.weather.data.model

data class ForecastItem(
    val time: String,
    val temperature: Double,
    val weatherSymbol: WeatherCondition

)