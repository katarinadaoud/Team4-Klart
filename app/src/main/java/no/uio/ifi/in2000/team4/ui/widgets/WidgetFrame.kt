package no.uio.ifi.in2000.team4.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@Composable
fun WidgetFrame(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AppTheme.weather.cardBackground)
            .padding(14.dp)
    ) {
        content()
    }
}


//@Composable
//fun WidgetFrame(
//    modifier: Modifier = Modifier,
//    key: String,
//    location: Coordinates,
//    time: Instant,
//    widget: Widget
//) {
//    Box(
//        modifier = modifier
//        .clip(RoundedCornerShape(20.dp))
//        .background(AppTheme.weather.cardBackground)
//        .padding(14.dp)
//    ) {
//        widget.content(Modifier, key, location, time)
//    }
//}