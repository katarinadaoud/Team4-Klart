package no.uio.ifi.in2000.team4.data.uv.models

import androidx.annotation.StringRes
import no.uio.ifi.in2000.team4.R

data class UvMeasurement(
    val uvi: Double,
    val level: UvLevel
)

enum class UvLevel(@StringRes val labelRes: Int) {
    LOW(R.string.uv_level_low),
    MODERATE(R.string.uv_level_moderate),
    HIGH(R.string.uv_level_high),
    VERY_HIGH(R.string.uv_level_very_high),
    EXTREME(R.string.uv_level_extreme);

    companion object {
        fun fromIndex(uvi: Double): UvLevel = when {
            uvi < 2.5 -> LOW
            uvi < 5.5 -> MODERATE
            uvi < 7.5 -> HIGH
            uvi < 10.5 -> VERY_HIGH
            else -> EXTREME
        }
    }
}
