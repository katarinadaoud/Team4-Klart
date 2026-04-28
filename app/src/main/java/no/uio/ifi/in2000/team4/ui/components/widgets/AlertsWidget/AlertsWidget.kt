package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCard
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCardVariant
import no.uio.ifi.in2000.team4.ui.theme.spacing
import java.time.Instant

class AlertsWidget : Widget {
    override val name = "Farevarsler"
    override val id = "alerts.local"
    override val size = WidgetSize.TwoByOne

    @Composable
    override fun Content(modifier: Modifier, location: Coordinates, referenceTime: Instant) {
        View(modifier, location, referenceTime)
    }

    @Composable
    private fun View(
        modifier: Modifier,
        location: Coordinates,
        referenceTime: Instant,
        viewModel: AlertsWidgetViewModel = viewModel(key = id)
    ) {
        val widgetState by viewModel.widgetState.collectAsStateWithLifecycle()

        LaunchedEffect(location, referenceTime) {
            viewModel.updateParams(location, referenceTime)
        }

        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(modifier = Modifier.padding(MaterialTheme.spacing.cardPadding)) {
                Text(
                    text = stringResource(R.string.alerts_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                when (val state = widgetState) {
                    is QueryState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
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
                                text = stringResource(R.string.alerts_empty_state),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            // Show max 2 alerts on the dashboard to save space
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.data.take(2).forEach { alert ->
                                    AlertRow(alert)
                                }
                                if (state.data.size > 2) {
                                    Text(
                                        text = "+ ${state.data.size - 2} flere varsler (klikk for detaljer)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Connects the Drawer to display full details!
    override fun detail(location: Coordinates, referenceTime: Instant): DetailConfig {
        return DetailConfig.Drawer(
            onDismiss = { },
            content = { modifier ->
                val viewModel: AlertsWidgetViewModel = viewModel(key = id)
                AlertsDrawerContent(modifier, viewModel)
            }
        )
    }
}

@Composable
private fun AlertRow(alert: AlertUiModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(alert.typeColorHex.toColorInt()).copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(alert.levelColorHex.toColorInt()))
                .padding(horizontal = 12.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = alert.levelCode,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Column {
            Text(
                text = alert.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = alert.areas,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AlertsDrawerContent(modifier: Modifier = Modifier, viewModel: AlertsWidgetViewModel) {
    val widgetState by viewModel.widgetState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Lokale Farevarsler",
            style = MaterialTheme.typography.headlineSmall
        )

        when (val state = widgetState) {
            is QueryState.Loading -> CircularProgressIndicator()
            is QueryState.Error -> Text("Kunne ikke laste farevarsler.")
            is QueryState.Success -> {
                if (state.data.isEmpty()) {
                    Text(stringResource(R.string.alerts_empty_state))
                } else {
                    state.data.forEach { alert ->
                        WeatherAlertCard(
                            modifier = Modifier.fillMaxWidth(),
                            alert = alert.rawAlert,
                            variant = WeatherAlertCardVariant.Detailed
                        )
                    }
                }
            }
        }
    }
}