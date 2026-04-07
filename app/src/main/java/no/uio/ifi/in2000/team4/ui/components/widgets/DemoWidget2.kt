package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.data.query.QueryState
import org.maplibre.android.geometry.LatLng
import kotlinx.datetime.Instant
import androidx.compose.runtime.getValue
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime


/**
 * A demo widget with a detail view, demonstrating the full [Widget] lifecycle.
 *
 * Unlike [DemoWidget], this widget overrides [detailConfig] to provide
 * a [DetailConfig.Drawer] with dismiss behavior. Use this as a reference
 * for building widgets that expand to a drawer on tap.
 *
 * Shows: Content (card) → tap → Detail (drawer) → dismiss → back to card.
 */
class DemoWidget2 : Widget {
    override val key = "Demo2"
    override val size = WidgetSize.TwoByTwo

    @Composable
    override fun Content(
        modifier: Modifier,
        location: LatLng,
        referenceTime: Instant
    ) {
        val local = referenceTime.toLocalDateTime(TimeZone.currentSystemDefault())

        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "%02d:%02d:%02d".format(local.hour, local.minute, local.second),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${local.dayOfMonth}. ${local.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${local.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${"%.4f".format(location.latitude)}°N, ${"%.4f".format(location.longitude)}°E",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    override fun detailConfig(location: LatLng, referenceTime: Instant): DetailConfig {
        val local = referenceTime.toLocalDateTime(TimeZone.currentSystemDefault())

        return DetailConfig.Drawer(
            onDismiss = { },
            content = { modifier ->
                Column(modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "%02d:%02d:%02d".format(local.hour, local.minute, local.second),
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text = "${local.dayOfMonth}. ${local.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${local.year}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Latitude: ${"%.6f".format(location.latitude)}°",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Longitude: ${"%.6f".format(location.longitude)}°",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        )
    }
}