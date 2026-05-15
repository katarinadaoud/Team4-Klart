package no.uio.ifi.in2000.team4.data.uv

import no.uio.ifi.in2000.team4.data.uv.dtos.UvAlbedo
import no.uio.ifi.in2000.team4.data.uv.dtos.UvOctal
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode

fun WeatherSymbolCode.toUvOctal(): UvOctal {
    val token = name.lowercase()
    return when {
        "rain" in token || "sleet" in token || "snow" in token -> UvOctal.RAIN
        "cloudy" in token || "fog" in token -> UvOctal.CLOUD
        else -> UvOctal.SUN
    }
}

fun WeatherSymbolCode.toUvAlbedo(): UvAlbedo {
    val token = name.lowercase()
    return if ("snow" in token || "sleet" in token) UvAlbedo.SNOW else UvAlbedo.NOSNOW
}
