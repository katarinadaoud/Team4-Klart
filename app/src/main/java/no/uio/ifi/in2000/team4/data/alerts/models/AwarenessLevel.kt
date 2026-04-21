package no.uio.ifi.in2000.team4.data.alerts.models

import androidx.annotation.StringRes
import kotlinx.serialization.SerialName
import no.uio.ifi.in2000.team4.R

enum class AwarenessLevel(val code: Int, val color: String, @StringRes val labelRes: Int) {
    @SerialName("Minor")
    MINOR(1, "#6cf198", R.string.awareness_level_minor),

    @SerialName("Moderate")
    MODERATE(2, "#ffd047", R.string.awareness_level_moderate),

    @SerialName("Severe")
    SEVERE(3, "#ff9a23", R.string.awareness_level_severe),

    @SerialName("Extreme")
    EXTREME(4, "#ff3130", R.string.awareness_level_extreme)
}

