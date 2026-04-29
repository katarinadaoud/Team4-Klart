package no.uio.ifi.in2000.team4.ui.utils.formatting

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.time.Instant
import java.util.Date

@Composable
fun Instant.toTimeHourMinuteString(): String {
    val context = LocalContext.current
    val date = Date(this.toEpochMilli())

    return DateFormat.getTimeFormat(context).format(date)
}