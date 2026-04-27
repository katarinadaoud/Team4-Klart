package no.uio.ifi.in2000.team4.core.model

import org.maplibre.android.geometry.LatLng
import kotlin.math.floor
import kotlin.math.pow

data class Coordinates(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double = 0.0
)

fun Coordinates.reducePrecision(digits: Int): Coordinates {
    val factor = 10.0.pow(digits)

    return Coordinates(
        latitude = floor(this.latitude * factor) / factor,
        longitude = floor(this.longitude * factor) / factor,
        altitude = this.altitude
    )
}

fun Coordinates.toLatLng(): LatLng = LatLng(latitude, longitude)

fun LatLng.toCoordinates(): Coordinates = Coordinates(latitude, longitude, altitude)
