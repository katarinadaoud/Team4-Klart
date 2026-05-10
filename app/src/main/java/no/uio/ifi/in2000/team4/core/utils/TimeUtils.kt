package no.uio.ifi.in2000.team4.core.utils

import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

fun String?.toInstantOrNull(): Instant? = try {
//    this?.let(Instant::parse)
    this?.let { OffsetDateTime.parse(it).toInstant() }
} catch (e: DateTimeParseException) {
    null
}