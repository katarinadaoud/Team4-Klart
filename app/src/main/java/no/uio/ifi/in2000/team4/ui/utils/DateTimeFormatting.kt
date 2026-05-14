package no.uio.ifi.in2000.team4.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun rememberDateTimeFormatter(
    dateStyle: FormatStyle = FormatStyle.LONG,
    timeStyle: FormatStyle = FormatStyle.SHORT,
): DateTimeFormatter {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale, dateStyle, timeStyle) {
        DateTimeFormatter
            .ofLocalizedDateTime(dateStyle, timeStyle)
            .withLocale(locale)
            .withZone(ZoneId.systemDefault())
    }
}

@Composable
fun formatLocalizedDateTime(
    iso: String,
    dateStyle: FormatStyle = FormatStyle.MEDIUM,
    timeStyle: FormatStyle = FormatStyle.SHORT,
): String = rememberDateTimeFormatter(dateStyle, timeStyle)
    .format(OffsetDateTime.parse(iso))
