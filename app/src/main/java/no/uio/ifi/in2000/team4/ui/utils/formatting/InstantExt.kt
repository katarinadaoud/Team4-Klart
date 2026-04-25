package no.uio.ifi.in2000.team4.ui.utils.formatting

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun Instant.toTimeHourMinuteString(): String {
    val formatter = DateTimeFormatter.ofPattern("HH.mm") // Todo: Change to R.string
    return this.atZone(ZoneId.systemDefault()).format(formatter)
}