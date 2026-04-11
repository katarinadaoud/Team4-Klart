package no.uio.ifi.in2000.team4.data.alerts.models

import androidx.annotation.StringRes
import no.uio.ifi.in2000.team4.R


/**
 * CAP awareness types with colors inspired by varsom.no category styling.
 *
 * @param code  numeric code from the CAP awareness_type parameter
 * @param color hex color for map polygon fill, unique per hazard type
 */
enum class AwarenessType(val code: Int, val color: String, @StringRes val labelRes: Int) {
    WIND(1, "#CC5500", R.string.awareness_type_wind),
    SNOW_ICE(2, "#66BBEE", R.string.awareness_type_snow_ice),
    THUNDERSTORM(3, "#DDAA00", R.string.awareness_type_thunderstorm),
    FOG(4, "#BBBBBB", R.string.awareness_type_fog),
    HIGH_TEMPERATURE(5, "#CC0000", R.string.awareness_type_high_temperature),
    LOW_TEMPERATURE(6, "#3366CC", R.string.awareness_type_low_temperature),
    COASTAL_EVENT(7, "#117788", R.string.awareness_type_coastal_event),
    FOREST_FIRE(8, "#DD4400", R.string.awareness_type_forest_fire),
    AVALANCHES(9, "#AA3377", R.string.awareness_type_avalanches),
    RAIN(10, "#2277BB", R.string.awareness_type_rain),
    FLOODING(12, "#0055AA", R.string.awareness_type_flooding),
    RAIN_FLOOD(13, "#4488CC", R.string.awareness_type_rain_flood),
    MARINE_HAZARD(14, "#006688", R.string.awareness_type_marine_hazard),
    DROUGHT(15, "#AA7700", R.string.awareness_type_drought);

    companion object {
        private val byCode = entries.associateBy { it.code }

        fun fromCode(code: Int): AwarenessType {
            return byCode.getValue(code)
        }
    }
}
