package no.uio.ifi.in2000.team4.data.location

import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.android.geometry.LatLng

data class Location(
    val name: String,
    val coordinates: Coordinates
) {
    companion object {
        val DEFAULT = Location(
            name = "Oslo",
            coordinates = OSLO
        )
    }
}