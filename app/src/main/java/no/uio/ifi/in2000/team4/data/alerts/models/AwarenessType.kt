package no.uio.ifi.in2000.team4.data.alerts.models


enum class AwarenessType(val code: Int) {
    WIND(1),
    SNOW_ICE(2),
    THUNDERSTORM(3),
    FOG(4),
    HIGH_TEMPERATURE(5),
    LOW_TEMPERATURE(6),
    COASTAL_EVENT(7),
    FOREST_FIRE(8),
    AVALANCHES(9),
    RAIN(10),
    FLOODING(12),
    RAIN_FLOOD(13),
    MARINE_HAZARD(14),
    DROUGHT(15);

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
