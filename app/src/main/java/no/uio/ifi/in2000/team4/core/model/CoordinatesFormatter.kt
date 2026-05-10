package no.uio.ifi.in2000.team4.core.model

import kotlin.math.abs

fun Coordinates.toDisplayString(): String {
    val rounded = this.reducePrecision(2)
    val latDirection = if (rounded.latitude >= 0) "N" else "S"
    val lonDirection = if (rounded.longitude >= 0) "E" else "W"

    val latFormatted = "${abs(rounded.latitude)}° $latDirection"
    val lonFormatted = "${abs(rounded.longitude)}° $lonDirection"

    return "$latFormatted, $lonFormatted"
}