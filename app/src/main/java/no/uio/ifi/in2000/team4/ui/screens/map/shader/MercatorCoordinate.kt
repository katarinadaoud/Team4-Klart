package no.uio.ifi.in2000.team4.ui.screens.map.shader

import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.tan

/**
 * A point in MapLibre's [0,1] tile-space Mercator projection.
 *
 * This is NOT raw EPSG:3857 metres — it's the normalized Mercator the
 * MapLibre vertex shader expects: `(0,0)` = top-left of the world tile,
 * `(1,1)` = bottom-right, y increases going south.  The vertex shader in
 * `weather_shader_layer.cpp` multiplies these by `512 * 2^zoom` to get
 * tile-pixel coordinates, then feeds those to MapLibre's projectionMatrix.
 *
 * The forward formula is the standard Web Mercator projection with a
 * y-flip and a normalization step baked in:
 *   x = (lng + 180) / 360
 *   y = (1 - ln(tan(π/4 + latRad/2)) / π) / 2
 */
data class MercatorCoordinate(val x: Double, val y: Double) {
    companion object {
        fun fromLngLat(lng: Double, lat: Double): MercatorCoordinate {
            val x = (lng + 180.0) / 360.0
            val latRad = lat * PI / 180.0
            val y = (1.0 - ln(tan(PI / 4.0 + latRad / 2.0)) / PI) / 2.0
            return MercatorCoordinate(x, y)
        }
    }
}
