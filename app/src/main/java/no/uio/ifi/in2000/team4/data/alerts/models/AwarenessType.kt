package no.uio.ifi.in2000.team4.data.alerts.models


/**
 * CAP awareness types with colors inspired by varsom.no category styling.
 *
 * @param code  numeric code from the CAP awareness_type parameter
 * @param color hex color for map polygon fill, unique per hazard type
 */
enum class AwarenessType(val code: Int, val color: String) {
    WIND(1, "#CC5500"),
    SNOW_ICE(2, "#66BBEE"),
    THUNDERSTORM(3, "#DDAA00"),
    FOG(4, "#BBBBBB"),
    HIGH_TEMPERATURE(5, "#CC0000"),
    LOW_TEMPERATURE(6, "#3366CC"),
    COASTAL_EVENT(7, "#117788"),
    FOREST_FIRE(8, "#DD4400"),
    AVALANCHES(9, "#AA3377"),
    RAIN(10, "#2277BB"),
    FLOODING(12, "#0055AA"),
    RAIN_FLOOD(13, "#4488CC"),
    MARINE_HAZARD(14, "#006688"),
    DROUGHT(15, "#AA7700");

    companion object {
        private val byCode = entries.associateBy { it.code }

        private val displayNames = mapOf(
            WIND to "Vind",
            SNOW_ICE to "Snø eller is",
            THUNDERSTORM to "Tordenvær",
            FOG to "Tåke",
            HIGH_TEMPERATURE to "Høy temperatur",
            LOW_TEMPERATURE to "Lav temperatur",
            COASTAL_EVENT to "Kyst-hendelse",
            FOREST_FIRE to "Skogbrann",
            AVALANCHES to "Snøskred",
            RAIN to "Regn",
            FLOODING to "Flom",
            RAIN_FLOOD to "Regnflom",
            MARINE_HAZARD to "Maritim fare",
            DROUGHT to "Tørke",
        )

        fun fromCode(code: Int): AwarenessType {
            return byCode.getValue(code)
        }

        fun AwarenessType.displayName(): String {
            return displayNames[this]!!
        }
    }
}
