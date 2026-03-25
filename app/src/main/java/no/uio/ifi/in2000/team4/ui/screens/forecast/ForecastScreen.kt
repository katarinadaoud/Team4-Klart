package no.uio.ifi.in2000.team4.ui.screens.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ForecastScreen(
    modifier: Modifier = Modifier,
    viewModel: ForecastScreenViewModel = viewModel()
) {
    val currentWeatherState by viewModel.currentWeather.state.collectAsStateWithLifecycle()
    val forecastState by viewModel.forecast.state.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Current weather hero card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when (val result = currentWeatherState) {
                        is QueryState.Loading -> CircularProgressIndicator()
                        is QueryState.Error -> Text(
                            "Error: ${result.exception.message}",
                            color = MaterialTheme.colorScheme.error
                        )
                        is QueryState.Success -> {
                            val current = result.data
                            if (current != null) {
                                Text(
                                    "Oslo",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    "${current.temperature.toInt()}°",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    current.weatherSymbol?.toDisplayText() ?: "Unknown",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                Text("No current weather data")
                            }
                        }
                    }
                }
            }
        }

        // Forecast list grouped by date
        when (val result = forecastState) {
            is QueryState.Loading -> item {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            is QueryState.Error -> item {
                Text(
                    "Error: ${result.exception.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
            is QueryState.Success -> {
                val grouped = result.data.groupBy { it.time.substring(0, 10) }
                grouped.forEach { (date, dataPoints) ->
                    item(key = date) {
                        Text(
                            formatDate(date),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 4.dp)
                        )
                    }
                    items(dataPoints, key = { it.time }) { dataPoint ->
                        ForecastRow(dataPoint)
                    }
                }
            }
        }
    }
}

@Composable
private fun ForecastRow(dataPoint: WeatherDataPoint) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        Column {
            Text(formatTime(dataPoint.time), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.outline)
            Text(dataPoint.weatherSymbol?.toDisplayText() ?: "", style = MaterialTheme.typography.bodyMedium)
        }
        Text("${dataPoint.temperature.toInt()}°", style = MaterialTheme.typography.displayMedium)
    }
}

private fun WeatherSymbolCode.toDisplayText(): String =
    name.lowercase()
        .replace(Regex("(?<=[a-z])(?=heavy|light|rain|snow|sleet|shower|thunder|and|cloudy|sky|fair|polar|twilight|fog)"), " ")
        .replace('_', ' ')
        .replaceFirstChar { it.uppercase() }

private fun formatTime(time: String): String {
    val formatter = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/Oslo"))
    return formatter.format(Instant.parse(time))
}

private fun formatDate(dateStr: String): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE d MMM", Locale.ENGLISH)
    return LocalDate.parse(dateStr).format(formatter)
}
