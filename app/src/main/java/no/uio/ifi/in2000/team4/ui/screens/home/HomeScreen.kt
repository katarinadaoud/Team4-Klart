package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.delay
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.location.SelectedLocation
import no.uio.ifi.in2000.team4.ui.components.widgetCards.WidgetInfo
import no.uio.ifi.in2000.team4.ui.components.widgetCards.implementations.CurrentWeatherWidgetCard
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import no.uio.ifi.in2000.team4.ui.widgets.Widget
import java.time.Instant
import java.time.ZoneId

/**
 * As far as @author has found, there is no suitable way to define a contract
 * for which elements a Composable must contain, since interface inheritance
 * should not be used in the UI layer.
 *
 * One alternative is to define a contract through a Slot API. However, as I
 * interpret this pattern, it is better suited for composables that share the
 * same structural shape, such as news articles,
 *
 * In WidgetCardTemplates.kt, I have provided a suggested usage pattern,
 * but I don’t know if this is the correct way to use it,
 * since the weather widgets have a somewhat inconsistent design
 */

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeScreenViewModel: HomeScreenViewModel = hiltViewModel()
) {
    Column {
        Widget.DayForecast.content(
            Modifier,
            "test",
            OSLO,
            Instant.now()
        )
    }
}

@Composable
fun HomeScreenContent(
    data: HomeScreenData,
    isRefreshing: Boolean,
    onUpdateButtonClick: () -> Unit,
    onInfoClick: (WidgetInfo) -> Unit,
    modifier: Modifier = Modifier
) {

    var currentTime by remember { mutableStateOf(Instant.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000) // Change to 6000ms after testing
            currentTime = Instant.now()
        }
    }

    Column(modifier = modifier.padding(16.dp)) {
        Button(
            onClick = onUpdateButtonClick,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(stringResource(R.string.home_refresh_all))
        }

        CurrentWeatherWidgetCard(
            modifier = Modifier,
            nowcast = data.weatherData.nowcast,
            currentTime = currentTime,
            location = data.location,
            onInfoClick = { onInfoClick(WidgetInfo.CURRENT_WEATHER) }
        )
    }
}

@Composable
fun TopWidget(
    modifier: Modifier,
    location: SelectedLocation,
    currentTime: Instant,
) {

    val local = currentTime.atZone(ZoneId.systemDefault())

    Box(
        modifier = modifier
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.Companion.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.Companion.CenterHorizontally
        ) {
            Text(
                text = "%02d:%02d:%02d".format(local.hour, local.minute, local.second),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${local.dayOfMonth}. ${
                    local.month.name.lowercase().replaceFirstChar { it.uppercase() }
                } ${local.year}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${"%.4f".format(location.coordinates.latitude)}°N, ${"%.4f".format(location.coordinates.longitude)}°E",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}