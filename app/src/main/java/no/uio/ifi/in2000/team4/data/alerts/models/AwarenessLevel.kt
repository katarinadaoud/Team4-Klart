package no.uio.ifi.in2000.team4.data.alerts.models

enum class AwarenessLevel(val code: Int) {
    MINOR(1),
    MODERATE(2),
    SEVERE(3),
    EXTREME(4);

    companion object {
        private val byCode = entries.associateBy { it.code }

        fun fromCode(code: Int): AwarenessLevel {
            return byCode.getValue(code)
        }
    }
}
