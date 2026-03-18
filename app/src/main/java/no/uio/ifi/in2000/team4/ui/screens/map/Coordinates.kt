package no.uio.ifi.in2000.team4.ui.screens.map

/**
 * Simple immutable wrapper for a geographic coordinate.
 */
data class Coordinates(
    val latitude: Double,
    val longitude: Double
)

val OSLO = Coordinates(59.91, 10.75)
