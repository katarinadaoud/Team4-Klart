package no.uio.ifi.in2000.team4.core.model

import no.uio.ifi.in2000.team4.ui.utils.location.OSLO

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