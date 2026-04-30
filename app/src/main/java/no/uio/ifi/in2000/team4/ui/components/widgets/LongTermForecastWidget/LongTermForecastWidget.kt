package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.spacing
import java.time.Instant
import java.time.format.TextStyle
import java.util.Locale

class LongTermForecastWidget : Widget {
    override val name = "Værvarsel"
    override val id = "forecast.longterm"
    override val size = WidgetSize.TwoByTwo

    @Composable
    override fun Content(modifier: Modifier, location: Coordinates, referenceTime: Instant) {
        val viewModel: LongTermForecastViewModel = viewModel(key = id)
        val state by viewModel.dailyForecast.collectAsStateWithLifecycle()

        LaunchedEffect(location) { viewModel.updateLocation(location) }

        Column(modifier = modifier.padding(MaterialTheme.spacing.cardPadding)) {
            Text(
                text = stringResource(R.string.forecast_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val result = state) {
                is QueryState.Success -> {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        result.data.forEach { day ->
                            DayRow(day)
                        }
                    }
                }

                is QueryState.Loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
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
            }
        }
    }

    @Composable
    private fun DayRow(day: DailyForecastSummary) {
        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = day.date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
                    .replaceFirstChar { it.uppercase() },
                modifier = Modifier.weight(2f),
                style = MaterialTheme.typography.bodyLarge
            )

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                day.symbol?.let {
                    WeatherSymbol(symbol = it, modifier = Modifier.size(24.dp))
                }
            }

            if (day.windSpeed != null) {
                Text(
                    text = "${day.windSpeed.toInt()} m/s ${day.windDirection?.name ?: ""}",
                    modifier = Modifier.weight(1.5f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            } else {
                // If wind data is missing, we keep the spacing consistent
                Spacer(modifier = Modifier.weight(1.5f))
            }

            // 4. Min and Max Temperatures
            Text(
                text = "${day.minTemp.toInt()}° - ${day.maxTemp.toInt()}°",
                modifier = Modifier.weight(1.5f),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.End
            )
        }
    }
}
