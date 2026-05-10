package no.uio.ifi.in2000.team4.core.model

import kotlinx.serialization.Serializable
import org.maplibre.android.geometry.LatLng
import kotlin.math.pow
import kotlin.math.round

@Serializable
data class Coordinates(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double = 0.0
)

fun Coordinates.reducePrecision(digits: Int): Coordinates {
    val factor = 10.0.pow(digits)

    return Coordinates(
        latitude = round(this.latitude * factor) / factor,
        longitude = round(this.longitude * factor) / factor,
        altitude = this.altitude
    )
}

fun Coordinates.toLatLng(): LatLng = LatLng(latitude, longitude)

fun LatLng.toCoordinates(): Coordinates = Coordinates(latitude, longitude, altitude)