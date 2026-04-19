package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.theme.spacing
import org.maplibre.android.geometry.LatLng
import java.time.Instant

class TextForecastWidget : Widget {
    override val name = "Weather Summary"
    override val id = "text.forecast.daily"
    override val size = WidgetSize.TwoByOne

    @Composable
    override fun Content(modifier: Modifier, location: LatLng, referenceTime: Instant) {
        View(modifier, location, referenceTime)
    }

    @Composable
    private fun View(
        modifier: Modifier,
        location: LatLng,
        referenceTime: Instant,
        viewModel: TextForecastViewModel = viewModel(key = id)
    ) {
        val forecastState by viewModel.forecastState.collectAsStateWithLifecycle()

        LaunchedEffect(location, referenceTime) {
            viewModel.updateParams(location, referenceTime)
        }

        // Unified Styling Wrapper
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(modifier = Modifier.padding(MaterialTheme.spacing.cardPadding)) {
                Text(
                    text = stringResource(R.string.text_forecast_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                when (val state = forecastState) {
                    is QueryState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    is QueryState.Error -> {
                        Text(
                            text = stringResource(
                                R.string.error_with_message,
                                state.exception.message ?: ""
                            ),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    is QueryState.Success -> {
                        if (state.data.isEmpty()) {
                            Text(
                                text = "No detailed forecast available for this area.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            state.data.forEach { forecast ->
                                Text(
                                    text = forecast.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = forecast.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    override fun detail(location: LatLng, referenceTime: Instant): DetailConfig {
        return DetailConfig.None
    }
}