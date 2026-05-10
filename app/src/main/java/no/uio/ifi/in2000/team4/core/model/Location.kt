package no.uio.ifi.in2000.team4.core.model

import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO

@Serializable
data class Location(
    val name: String,
    val displayName: String? = null,
    val timeZone: String, // endre format
    val coordinates: Coordinates
) {
    companion object {
        val DEFAULT = Location(
            name = "Oslo",
            coordinates = OSLO,
            timeZone = "+02:00"
        )
    }
}