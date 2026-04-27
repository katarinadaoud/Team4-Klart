package no.uio.ifi.in2000.team4.data.geocoding.models

import no.uio.ifi.in2000.team4.core.model.Coordinates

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

    val coordinates: Coordinates,
    val extent: List<Double>? = null // This can perhaps be omitted?
)


data class Address(
    val line1: String,
    val line2: String
)

fun Place.toAddress(): Address {
    val line1 = this.name ?: listOfNotNull(
        this.street,
        this.houseNumber
    ).joinToString(" ")

    var line2 = listOfNotNull(
        this.postCode,
        this.city ?: this.locality,
    ).joinToString(" ")

    if (this.country != null) {
        if (line2.isNotEmpty()) {
            line2 += ", "
        }

        line2 += this.country
    }

    return Address(
        line1,
        line2
    )
}