package no.uio.ifi.in2000.team4.ui.utils.location

import org.maplibre.android.geometry.LatLng
import kotlin.math.floor
import kotlin.math.pow

fun LatLng.limitedPrecision(digits: Int): LatLng {
    val factor = 10.0.pow(digits)

    return LatLng(
        latitude = floor(this.latitude * factor) / factor,
        longitude = floor(this.longitude * factor) / factor,
        altitude = this.altitude
    );
}