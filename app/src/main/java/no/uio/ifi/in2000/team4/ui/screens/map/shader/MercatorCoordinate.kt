package no.uio.ifi.in2000.team4.ui.screens.map.shader

import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.tan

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
