package no.uio.ifi.in2000.team4.data.location

import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.android.geometry.LatLng

data class SelectedLocation(
    val name: String,
    val coordinates: LatLng
) {
    companion object {
        val DEFAULT = SelectedLocation(
            name = "Oslo",
            coordinates = LatLng(OSLO)
        )
    }
}