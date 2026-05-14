package no.uio.ifi.in2000.team4.core.model

import androidx.annotation.StringRes
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.R

@Serializable
enum class ThemePreference(@StringRes val labelRes: Int) {
    AUTO(R.string.auto),
    CLEAR(R.string.weather_symbol_clearsky_day),
    OVERCAST(R.string.weather_symbol_cloudy),
    PRECIPITATION(R.string.weather_symbol_rain),
    SUNRISE(R.string.home_sunrise),
    NIGHT(R.string.night),
}
