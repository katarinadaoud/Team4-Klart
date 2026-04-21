package no.uio.ifi.in2000.team4.data.weather.model

import java.time.Instant


data class WeatherDataBundle(
//    val textForecast: String,
//    val sunrise: String,
    val currentWeather: WeatherDataPoint?,
    val forecast: List<WeatherDataPoint>,
    val lastUpdated: Instant?
)