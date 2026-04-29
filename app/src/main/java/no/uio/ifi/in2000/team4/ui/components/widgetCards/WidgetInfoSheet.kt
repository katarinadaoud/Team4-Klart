package no.uio.ifi.in2000.team4.ui.components.widgetCards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.ui.components.widgetCards.implementations.CurrentWeatherDrawer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetInfoSheet(
    widget: WidgetInfo,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = widget.title,
                style = MaterialTheme.typography.headlineSmall,
            )

            when (widget) {
                WidgetInfo.CURRENT_WEATHER                  -> CurrentWeatherDrawer(onDismiss = onDismiss)
                WidgetInfo.PRECIPITATION_NEXT_90_MINUTES    -> Unit
            }

            Button(onClick = onDismiss) { // Button is only for testing.
                Text("Lukk")
            }
        }
    }
}