package no.uio.ifi.in2000.team4.ui.screens.forecast.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint

@Composable
fun CurrentWeatherCard(
    modifier: Modifier = Modifier,
    locationName: String,
    weather: WeatherDataPoint
) {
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