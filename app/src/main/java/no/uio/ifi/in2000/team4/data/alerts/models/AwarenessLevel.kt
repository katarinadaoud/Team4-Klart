package no.uio.ifi.in2000.team4.data.alerts.models

enum class AwarenessLevel(val code: Int, val color: String) {
    MINOR(1, "#6cf198"),
    MODERATE(2, "#ffd047"),
    SEVERE(3, "#ff9a23"),
    EXTREME(4, "#ff3130");

    companion object {
        private val byCode = entries.associateBy { it.code }

        fun fromCode(code: Int): AwarenessLevel {
            return byCode.getValue(code)
        }
    }
}
