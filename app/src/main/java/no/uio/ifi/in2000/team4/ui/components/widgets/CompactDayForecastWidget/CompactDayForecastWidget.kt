// team4/ui/components/widgets/CompactDayForecastWidget/CompactDayForecastWidget.kt
package no.uio.ifi.in2000.team4.ui.components.widgets.CompactDayForecastWidget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.components.widgets.Widget
import no.uio.ifi.in2000.team4.ui.components.widgets.WidgetSize
import no.uio.ifi.in2000.team4.ui.theme.spacing
import java.time.Instant

class CompactDayForecastWidget : Widget {
    override val name = "Neste 24 timer"
    override val id = "compact.forecast.day"
    override val size = WidgetSize.TwoByOne // Defines the layout span in your dashboard

    @Composable
    override fun Content(
        modifier: Modifier,
        location: Coordinates,
        referenceTime: Instant
    ) {
        // Delegate to a private View method that injects the ViewModel
        View(modifier, location)
    }

    @Composable
    private fun View(
        modifier: Modifier,
        location: Coordinates,
        viewModel: CompactDayForecastViewModel = viewModel(key = id)
    ) {
        val uiState by viewModel.uiState.collectAsState()

        // Load data when the widget enters the composition or location changes
//        LaunchedEffect(location) {
//            viewModel.loadForecast(location)
//        }

        // Use a Surface directly since we cannot wrap with the "Widget" interface
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(modifier = Modifier.padding(MaterialTheme.spacing.cardPadding)) {

                // Title
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    uiState.error != null -> {
                        Text(
                            text = uiState.error!!,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    uiState.columns.isNotEmpty() -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            uiState.columns.forEach { column ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Time Window (e.g. "12-18")
                                    Text(
                                        text = column.timeLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Weather Icon
                                    WeatherSymbol(
                                        symbol = WeatherSymbolCode.valueOf(column.symbolCode),
                                        modifier = Modifier.size(42.dp)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Temperature
                                    Text(
                                        text = "${column.temperature}°",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}