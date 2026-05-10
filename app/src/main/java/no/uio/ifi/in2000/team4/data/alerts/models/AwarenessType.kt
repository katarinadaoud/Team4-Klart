package no.uio.ifi.in2000.team4.data.alerts.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import androidx.annotation.StringRes
import no.uio.ifi.in2000.team4.R


/**
 * CAP awareness types.
 *
 * @param code  numeric code from the CAP awareness_type parameter
 */
@Serializable
enum class AwarenessType(val code: Int, @StringRes val labelRes: Int) {
    @SerialName("Wind")
    WIND(1, R.string.awareness_type_wind),

    @SerialName("SnowIce")
    SNOW_ICE(2, R.string.awareness_type_snow_ice),

    @SerialName("Thunderstorm")
    THUNDERSTORM(3, R.string.awareness_type_thunderstorm),

    @SerialName("Fog")
    FOG(4, R.string.awareness_type_fog),

    @SerialName("HighTemperature")
    HIGH_TEMPERATURE(5, R.string.awareness_type_high_temperature),

    @SerialName("LowTemperature")
    LOW_TEMPERATURE(6, R.string.awareness_type_low_temperature),

    @SerialName("CoastalEvent")
    COASTAL_EVENT(7, R.string.awareness_type_coastal_event),

    @SerialName("ForestFire")
    FOREST_FIRE(8, R.string.awareness_type_forest_fire),

    @SerialName("Avalanches")
    AVALANCHES(9, R.string.awareness_type_avalanches),

    @SerialName("Rain")
    RAIN(10, R.string.awareness_type_rain),

    @SerialName("Flooding")
    FLOODING(12, R.string.awareness_type_flooding),

    @SerialName("RainFlood")
    RAIN_FLOOD(13, R.string.awareness_type_rain_flood),

    @SerialName("MarineHazard")
    MARINE_HAZARD(14, R.string.awareness_type_marine_hazard),

    @SerialName("Drought")
    DROUGHT(15, R.string.awareness_type_drought);
}
