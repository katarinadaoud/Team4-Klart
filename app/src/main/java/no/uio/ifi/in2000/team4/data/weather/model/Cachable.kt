package no.uio.ifi.in2000.team4.data.weather.model

import java.time.Instant

interface Cachable {
    val expiresAt: Instant
    val updatedAt: Instant?
}