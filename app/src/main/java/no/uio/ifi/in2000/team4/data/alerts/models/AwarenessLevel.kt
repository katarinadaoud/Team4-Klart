package no.uio.ifi.in2000.team4.data.alerts.models

import androidx.annotation.StringRes
import no.uio.ifi.in2000.team4.R

enum class AwarenessLevel(val code: Int, val color: String, @StringRes val labelRes: Int) {
    MINOR(1, "#6cf198", R.string.awareness_level_minor),
    MODERATE(2, "#ffd047", R.string.awareness_level_moderate),
    SEVERE(3, "#ff9a23", R.string.awareness_level_severe),
    EXTREME(4, "#ff3130", R.string.awareness_level_extreme);

    companion object {
        private val byCode = entries.associateBy { it.code }

        fun fromCode(code: Int): AwarenessLevel {
            return byCode.getValue(code)
        }
    }
}

