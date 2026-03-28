package no.uio.ifi.in2000.team4.data.geocoding.models

data class Place(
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

    val coordinates: Coordinates? = null,
    val extent: List<Double>? = null // This can perhaps be omitted?
)

data class Coordinates(
    val lon: Double,
    val lat: Double
)