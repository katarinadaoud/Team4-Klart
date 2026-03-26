package no.uio.ifi.in2000.team4.data.alerts.models

/**
 * Warning severity levels with colors matching varsom.no.
 *
 * @param code  numeric code used in the CAP awareness_level parameter
 * @param color hex color string for map polygon fill
 */
enum class AwarenessLevel(val code: Int, val color: String) {
    MINOR(1, "#88C700"),
    MODERATE(2, "#FFD700"),
    SEVERE(3, "#ED6E24"),
    EXTREME(4, "#CC0000");

    companion object {
        private val byCode = entries.associateBy { it.code }

        fun fromCode(code: Int): AwarenessLevel {
            return byCode.getValue(code)
        }
    }
}
