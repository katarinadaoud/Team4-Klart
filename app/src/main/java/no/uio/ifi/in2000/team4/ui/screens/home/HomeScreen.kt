package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import org.maplibre.android.geometry.LatLng
import java.time.Instant
import java.time.ZoneId

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeScreenViewModel: HomeScreenViewModel = hiltViewModel()
) {

    val uiState by homeScreenViewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is HomeUiState.Error -> Text("Error accoured") // Todo: Make global error screen/message
        is HomeUiState.Loading -> LinearProgressIndicator()
        is HomeUiState.Success -> HomeScreenContent(
            data = state.data,
            isRefreshing = state.isRefreshing,
            onUpdateButtonClick = { homeScreenViewModel.refreshAll() },
            modifier = modifier
        )
    }

    var currentTime by remember { mutableStateOf(Instant.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000) // Change to 6000ms after testing
            currentTime = Instant.now()
        }
    }
}

@Composable
fun HomeScreenContent(
    data: HomeScreenData,
    isRefreshing: Boolean,
    onUpdateButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(modifier = modifier.padding(16.dp)) {
        Button(
            onClick = { },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(stringResource(R.string.home_refresh_all))
        }

        CurrentWeatherCardDemo(
            locationName = "Oslo", // Todo: Tmp. hard coded
            weather = data.weatherData.currentWeather
        )
    }


    // Her vises widgets
}

/* Only for demo/testing purposes */
@Composable
fun CurrentWeatherCardDemo(
    modifier: Modifier = Modifier,
    locationName: String,
    weather: WeatherDataPoint?
) {

    if (weather == null) return // Todo: Change: Only for testing/debugging

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                locationName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                "${weather.temperature.toInt()}°",
                style = TextStyle(
                    fontSize = 18.em,
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                weather.weatherSymbol?.let { stringResource(it.displayNameRes()) } ?: stringResource(R.string.weather_symbol_unknown),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}



@Composable
fun TopWidget(
    modifier: Modifier,
    location: LatLng,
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
                text = "${"%.4f".format(location.latitude)}°N, ${"%.4f".format(location.longitude)}°E",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}