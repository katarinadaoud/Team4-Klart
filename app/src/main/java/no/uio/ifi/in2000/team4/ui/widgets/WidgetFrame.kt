package no.uio.ifi.in2000.team4.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.core.model.Coordinates
import java.time.Instant

@Composable
fun WidgetFrame(
    modifier: Modifier = Modifier,
    key: String,
    location: Coordinates,
    time: Instant,
    widget: Widget
) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp)
    ) {
        widget.content(Modifier, key, location, time)
    }
}