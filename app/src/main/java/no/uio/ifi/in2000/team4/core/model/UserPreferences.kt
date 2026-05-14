package no.uio.ifi.in2000.team4.core.model

import kotlinx.serialization.Serializable

@Serializable
data class UserPreferences(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val language: String? = null,
    val theme: ThemePreference = ThemePreference.AUTO,
) {
    companion object {
        val DEFAULT = UserPreferences()
    }
}
