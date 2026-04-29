package no.uio.ifi.in2000.team4.core.utils

import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

fun String?.convertRfcDateTimeToInstant(): Instant? =
    this?.let { ZonedDateTime.parse(it, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant() }