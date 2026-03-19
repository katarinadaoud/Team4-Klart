package no.uio.ifi.in2000.team4.weather.data.model

data class CurrentWeather(
    val time: String,
    val currentWeatherSymbol: WeatherCondition,
    val currentTemperature: Double
)
