package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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

class SunUpAndDownWidget : Widget {
    override val name = "Sun"
    override val id = "sun"
    override val size = WidgetSize.OneByOne

    @Composable
    override fun Content(
        modifier: Modifier,
        location: LatLng,
        referenceTime: Instant,
    ) {
        View(modifier, location, referenceTime)
    }

    @Composable
    fun View(
        modifier: Modifier,
        location: LatLng,
        referenceTime: Instant,
        viewModel: SunUpAndDownViewModel = viewModel()
    ) {
        val sunEventsState by viewModel.sunEventsState.collectAsStateWithLifecycle()

        LaunchedEffect(location) {
            viewModel.updateLocation(location)
        }

        LaunchedEffect(referenceTime) {
            viewModel.updateReferenceTime(referenceTime)
        }

        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            when (val result = sunEventsState) {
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
                        text = stringResource(R.string.error_generic),
                        modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                is QueryState.Success -> {
                    Column(
                        modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.cardGap),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WbSunny,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = result.data.sunrise,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WbTwilight,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = result.data.sunset,
                                style = MaterialTheme.typography.titleMedium
                            )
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
