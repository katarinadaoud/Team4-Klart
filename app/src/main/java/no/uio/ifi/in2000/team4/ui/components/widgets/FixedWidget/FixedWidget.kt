package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.theme.spacing
import org.maplibre.android.geometry.LatLng
import java.time.Instant

class FixedWidget : Widget {
    override val name = "Location Details"
    override val id = "fixed.location"
    override val size = WidgetSize.OneByOne

    @Composable
    override fun Content(modifier: Modifier, location: LatLng, referenceTime: Instant) {
        View(modifier, location, referenceTime)
    }

    @Composable
    private fun View(
        modifier: Modifier,
        location: LatLng,
        referenceTime: Instant,
        viewModel: FixedWidgetViewModel = viewModel(key = id)
    ) {
        val widgetState by viewModel.widgetState.collectAsStateWithLifecycle()

        // The unified fix for the double network call!
        LaunchedEffect(location, referenceTime) {
            viewModel.updateParams(location, referenceTime)
        }

        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            when (val result = widgetState) {
                is QueryState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MaterialTheme.spacing.cardPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is QueryState.Error -> {
                    Text(
                        text = stringResource(
                            R.string.error_with_message,
                            result.exception.message ?: ""
                        ),
                        modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                is QueryState.Success -> {
                    Column(
                        modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = result.data.placeName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = result.data.timeString,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    override fun detail(location: LatLng, referenceTime: Instant): DetailConfig {
        return DetailConfig.None
    }
}