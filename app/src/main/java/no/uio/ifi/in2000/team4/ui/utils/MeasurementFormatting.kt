package no.uio.ifi.in2000.team4.ui.utils

import no.uio.ifi.in2000.team4.core.model.TemperatureUnit
import no.uio.ifi.in2000.team4.core.model.UserPreferences
import no.uio.ifi.in2000.team4.data.weather.dto.WeatherUnitDto
import no.uio.ifi.in2000.team4.data.weather.model.Measurement

fun Measurement.toPreferredUnit(prefs: UserPreferences): Measurement {
    if (unit == WeatherUnitDto.CELSIUS &&
        prefs.temperatureUnit == TemperatureUnit.FAHRENHEIT
    ) {
        return copy(amount = amount?.let { it * 9.0 / 5.0 + 32.0 })
    }
    return this
}
