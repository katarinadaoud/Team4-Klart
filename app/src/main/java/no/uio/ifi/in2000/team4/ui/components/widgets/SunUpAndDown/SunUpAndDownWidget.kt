package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.theme.spacing
import java.time.Instant

class SunUpAndDownWidget : Widget {
    override val name = "Sun"
    override val id = "sun"
    override val size = WidgetSize.OneByOne

    @Composable
    override fun Content(
        modifier: Modifier,
        location: Coordinates,
        referenceTime: Instant,
    ) {
        View(modifier, location, referenceTime)
    }

    @Composable
    fun View(
        modifier: Modifier,
        location: Coordinates,
        referenceTime: Instant,
        viewModel: SunUpAndDownViewModel = viewModel(key = id)
    ) {
        val sunEventsState by viewModel.sunEventsState.collectAsStateWithLifecycle()

        // 1. Single race-condition-free LaunchedEffect
        LaunchedEffect(location, referenceTime) {
            viewModel.updateParams(location, referenceTime)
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
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.cardGap),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WbSunny,
                                contentDescription = stringResource(R.string.astronomy_sunrise),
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
                                contentDescription = stringResource(R.string.astronomy_sunset),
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

    // 2. Restored the Drawer detail view
    override fun detail(location: Coordinates, referenceTime: Instant): DetailConfig {
        return DetailConfig.Drawer(
            onDismiss = { },
            content = { modifier ->
                val viewModel: SunUpAndDownViewModel = viewModel(key = id)
                SunPositionDrawerContent(modifier, viewModel)
            }
        )
    }
}

// 3. Completely "dumb" drawer content
@Composable
fun SunPositionDrawerContent(
    modifier: Modifier = Modifier,
    viewModel: SunUpAndDownViewModel
) {
    val sunEventsState by viewModel.sunEventsState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.astronomy_sunrise) + " & " + stringResource(
                R.string.astronomy_sunset
            ),
            style = MaterialTheme.typography.headlineSmall
        )

        HorizontalDivider(
            Modifier,
            DividerDefaults.Thickness,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        when (val state = sunEventsState) {
            is QueryState.Loading -> CircularProgressIndicator()
            is QueryState.Error -> Text(
                stringResource(
                    R.string.error_with_message,
                    state.exception.message ?: ""
                )
            )

            is QueryState.Success -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = Color(0xFFFFD600)
                        )
                        Text(
                            stringResource(R.string.astronomy_sunrise),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = state.data.sunrise,
                            style = MaterialTheme.typography.displaySmall
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.WbTwilight,
                            contentDescription = null,
                            tint = Color(0xFFFFAB40)
                        )
                        Text(
                            stringResource(R.string.astronomy_sunset),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = state.data.sunset,
                            style = MaterialTheme.typography.displaySmall
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}