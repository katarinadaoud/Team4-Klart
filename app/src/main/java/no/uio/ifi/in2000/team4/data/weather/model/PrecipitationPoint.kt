package no.uio.ifi.in2000.team4.data.weather.model

import java.time.Instant

data class PrecipitationPoint(
    val time: Instant,
    val rate: Double
)
