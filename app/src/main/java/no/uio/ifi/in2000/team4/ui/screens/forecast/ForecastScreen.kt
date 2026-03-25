package no.uio.ifi.in2000.team4.ui.screens.forecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.screens.forecast.components.CurrentWeatherCard
import no.uio.ifi.in2000.team4.ui.screens.forecast.components.ForecastCard
import no.uio.ifi.in2000.team4.ui.theme.Typography
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ForecastScreen(
    modifier: Modifier = Modifier,
    viewModel: ForecastScreenViewModel = viewModel()
) {
    val currentWeatherState by viewModel.currentWeather.state.collectAsStateWithLifecycle()
    val forecastState by viewModel.forecast.state.collectAsStateWithLifecycle()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Forecast", style = Typography.headlineLarge)
        Spacer(Modifier.height(16.dp))

        Column {
            when (val result = currentWeatherState) {
                is QueryState.Loading -> CircularProgressIndicator()
                is QueryState.Error -> Text(
                    "Error: ${result.exception.message}",
                    color = MaterialTheme.colorScheme.error
                )

                is QueryState.Success -> {
                    if (result.data != null) {
                        CurrentWeatherCard(
                            modifier = Modifier.fillMaxWidth(),
                            weather = result.data
                        )
                    } else {
                        Text("Failed to load Nowcast for Oslo")
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
                            ForecastCard(dataPoint)
                        }
                    }
                }
            }
        }
    }
}

private fun formatDate(dateStr: String): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.ENGLISH)
    return LocalDate.parse(dateStr).format(formatter)
}
