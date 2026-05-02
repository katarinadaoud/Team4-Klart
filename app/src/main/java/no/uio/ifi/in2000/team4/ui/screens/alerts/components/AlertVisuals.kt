package no.uio.ifi.in2000.team4.ui.screens.alerts.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessLevel
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessType

/**
 * Maps an alert's [AwarenessType] + [AwarenessLevel] to one of the bundled
 * Yr warning icons (https://nrkno.github.io/yr-warning-icons/), or a generic
 * coloured warning when no specific icon matches.
 *
 * Yr publishes icons in three colour tiers (yellow/orange/red); MINOR (level 1,
 * green) alerts are not shown on Yr, so we fall back to the yellow icon to
 * keep the sign visible if a backend ever sends one.
 */
@DrawableRes
fun alertWarningIcon(type: AwarenessType, level: AwarenessLevel): Int {
    val tier = when (level) {
        AwarenessLevel.MINOR, AwarenessLevel.MODERATE -> "yellow"
        AwarenessLevel.SEVERE -> "orange"
        AwarenessLevel.EXTREME -> "red"
    }
    val slug = when (type) {
        AwarenessType.WIND -> "wind"
        AwarenessType.SNOW_ICE -> "snow"
        AwarenessType.THUNDERSTORM -> "lightning"
        AwarenessType.FOG -> "generic"
        AwarenessType.HIGH_TEMPERATURE -> "generic"
        AwarenessType.LOW_TEMPERATURE -> "ice"
        AwarenessType.COASTAL_EVENT -> "stormsurge"
        AwarenessType.FOREST_FIRE -> "forestfire"
        AwarenessType.AVALANCHES -> "avalanches"
        AwarenessType.RAIN -> "rain"
        AwarenessType.FLOODING -> "flood"
        AwarenessType.RAIN_FLOOD -> "rainflood"
        AwarenessType.MARINE_HAZARD -> "stormsurge"
        AwarenessType.DROUGHT -> "generic"
    }
    return resolveIconRes(slug, tier) ?: R.drawable.icon_warning_extreme
}

/** Resolve `icon_warning_<slug>_<tier>` at runtime, falling back to generic. */
@DrawableRes
private fun resolveIconRes(slug: String, tier: String): Int? {
    val name = "icon_warning_${slug}_$tier"
    val direct = WARNING_ICON_RES[name]
    if (direct != null) return direct
    val genericName = "icon_warning_generic_$tier"
    return WARNING_ICON_RES[genericName]
}

private val WARNING_ICON_RES: Map<String, Int> = mapOf(
    "icon_warning_avalanches_yellow" to R.drawable.icon_warning_avalanches_yellow,
    "icon_warning_avalanches_orange" to R.drawable.icon_warning_avalanches_orange,
    "icon_warning_avalanches_red" to R.drawable.icon_warning_avalanches_red,
    "icon_warning_drivingconditions_yellow" to R.drawable.icon_warning_drivingconditions_yellow,
    "icon_warning_drivingconditions_orange" to R.drawable.icon_warning_drivingconditions_orange,
    "icon_warning_drivingconditions_red" to R.drawable.icon_warning_drivingconditions_red,
    "icon_warning_flood_yellow" to R.drawable.icon_warning_flood_yellow,
    "icon_warning_flood_orange" to R.drawable.icon_warning_flood_orange,
    "icon_warning_flood_red" to R.drawable.icon_warning_flood_red,
    "icon_warning_forestfire_yellow" to R.drawable.icon_warning_forestfire_yellow,
    "icon_warning_forestfire_orange" to R.drawable.icon_warning_forestfire_orange,
    "icon_warning_forestfire_red" to R.drawable.icon_warning_forestfire_red,
    "icon_warning_generic_yellow" to R.drawable.icon_warning_generic_yellow,
    "icon_warning_generic_orange" to R.drawable.icon_warning_generic_orange,
    "icon_warning_generic_red" to R.drawable.icon_warning_generic_red,
    "icon_warning_ice_yellow" to R.drawable.icon_warning_ice_yellow,
    "icon_warning_ice_orange" to R.drawable.icon_warning_ice_orange,
    "icon_warning_ice_red" to R.drawable.icon_warning_ice_red,
    "icon_warning_landslide_yellow" to R.drawable.icon_warning_landslide_yellow,
    "icon_warning_landslide_orange" to R.drawable.icon_warning_landslide_orange,
    "icon_warning_landslide_red" to R.drawable.icon_warning_landslide_red,
    "icon_warning_lightning_yellow" to R.drawable.icon_warning_lightning_yellow,
    "icon_warning_lightning_orange" to R.drawable.icon_warning_lightning_orange,
    "icon_warning_lightning_red" to R.drawable.icon_warning_lightning_red,
    "icon_warning_polarlow_yellow" to R.drawable.icon_warning_polarlow_yellow,
    "icon_warning_polarlow_orange" to R.drawable.icon_warning_polarlow_orange,
    "icon_warning_polarlow_red" to R.drawable.icon_warning_polarlow_red,
    "icon_warning_rain_yellow" to R.drawable.icon_warning_rain_yellow,
    "icon_warning_rain_orange" to R.drawable.icon_warning_rain_orange,
    "icon_warning_rain_red" to R.drawable.icon_warning_rain_red,
    "icon_warning_rainflood_yellow" to R.drawable.icon_warning_rainflood_yellow,
    "icon_warning_rainflood_orange" to R.drawable.icon_warning_rainflood_orange,
    "icon_warning_rainflood_red" to R.drawable.icon_warning_rainflood_red,
    "icon_warning_snow_yellow" to R.drawable.icon_warning_snow_yellow,
    "icon_warning_snow_orange" to R.drawable.icon_warning_snow_orange,
    "icon_warning_snow_red" to R.drawable.icon_warning_snow_red,
    "icon_warning_stormsurge_yellow" to R.drawable.icon_warning_stormsurge_yellow,
    "icon_warning_stormsurge_orange" to R.drawable.icon_warning_stormsurge_orange,
    "icon_warning_stormsurge_red" to R.drawable.icon_warning_stormsurge_red,
    "icon_warning_wind_yellow" to R.drawable.icon_warning_wind_yellow,
    "icon_warning_wind_orange" to R.drawable.icon_warning_wind_orange,
    "icon_warning_wind_red" to R.drawable.icon_warning_wind_red,
)

/**
 * Vivid hex colour that matches the Yr/varsom danger-level palette and pairs
 * with the warning icon tier returned by [alertWarningIcon].
 */
fun AwarenessLevel.composeColor(): Color = Color(color.toColorInt())
