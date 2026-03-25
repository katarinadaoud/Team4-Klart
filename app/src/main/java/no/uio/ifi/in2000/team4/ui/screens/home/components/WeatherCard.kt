package no.uio.ifi.in2000.team4.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint

@Composable
fun WeatherCard(modifier: Modifier = Modifier, location: String, weather: WeatherDataPoint) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        Column {
            Text("Today", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.outline)
            Text(location, style = MaterialTheme.typography.headlineMedium)
            Text(
                weather.weatherSymbol?.name?.lowercase()
                    ?.replace(Regex("(?<=[a-z])(?=heavy|light|rain|snow|sleet|shower|thunder|and|cloudy|sky|fair|polar|twilight|fog)"), " ")
                    ?.replace('_', ' ')
                    ?.replaceFirstChar { it.uppercase() } ?: "Unknown",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text("${weather.temperature.toInt()}°C", style = MaterialTheme.typography.displayMedium)
    }
}