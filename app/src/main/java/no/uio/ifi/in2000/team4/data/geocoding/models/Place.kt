package no.uio.ifi.in2000.team4.data.geocoding.models

import org.maplibre.android.geometry.LatLng

data class Place(
    val osmKey: String? = null,
    val osmValue: String? = null, // For later: Either go with osmValue or type.
    val type: String, // Refactor later to enum class. Check with Open Street Map put in enum class.
    val name: String? = null, // For locations without house number. Ex. "Institutt for informatikk"
    val postCode: String? = null,
    val street: String? = null,
    val houseNumber: String? = null, // For residential and other locations with house number
    val district: String? = null,
    val city: String? = null,
    val country: String? = null,
    val countryCode: String? = null,
    val locality: String? = null, // This can perhaps be omitted?

    val coordinates: LatLng,
    val extent: List<Double>? = null // This can perhaps be omitted?
)