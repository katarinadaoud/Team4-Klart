package no.uio.ifi.in2000.team4.ui.components.widgetCards.implementations

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.em
import no.uio.ifi.in2000.team4.data.location.SelectedLocation
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.ui.components.widgetCards.WidgetCardAction
import no.uio.ifi.in2000.team4.ui.components.widgetCards.WidgetCardTemplate
import no.uio.ifi.in2000.team4.ui.components.widgetCards.WidgetErrorContent
import no.uio.ifi.in2000.team4.ui.components.widgetCards.WidgetInfo
import java.time.Instant

@Composable
fun CurrentWeatherWidgetCard(
    modifier: Modifier = Modifier,
    location: SelectedLocation,
    nowcast: Nowcast?,
    onInfoClick: () -> Unit,
    currentTime: Instant
) {
    val meta = WidgetInfo.CURRENT_WEATHER
    WidgetCardTemplate(
        title = meta.title,
        updatedAt = nowcast?.updatedAt,
        modifier = modifier,
        action = meta.actionLabel?.let { label ->
            {
                WidgetCardAction(text = label, onClick = onInfoClick)
            }
        },
    ) {
        // TODO: Note: This only fixes rendering per widget tmp. Success state in HomeScreen must be handled better/refactor
        if (nowcast == null) {
            WidgetErrorContent(message = "Kunne ikke laste værdata")
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = location.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${nowcast.currentCondition.airTemperature.amount}°",
                    style = TextStyle(fontSize = 8.em),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = nowcast.nextHour.weatherSymbol.let { stringResource(it.displayNameRes()) },
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}