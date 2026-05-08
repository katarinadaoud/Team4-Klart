package no.uio.ifi.in2000.team4.ui.widgets.weather.hourlyForecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebaslogen.resaca.hilt.hiltViewModelScoped
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.widgets.WidgetFrame

@Composable
fun HourlyForecastWidget(
    modifier: Modifier = Modifier,
    key: String,
    location: Coordinates,
) {
    val viewModel: HourlyForecastViewModel = hiltViewModelScoped(key)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(location) {
        viewModel.updateLocation(location)
    }

    WidgetFrame(modifier = modifier) {
        HourlyForecastWidgetContent(items = uiState.items)
    }
}

@Composable
fun HourlyForecastWidgetContent(
    items: List<HourlyItem>,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(26.dp),
    ) {
        items(
            items = items,
            key = { item ->
                when (item) {
                    is HourlyItem.Weather -> "w-${item.label}"
                    is HourlyItem.Sunrise -> "sr-${item.time}"
                    is HourlyItem.Sunset -> "ss-${item.time}"
                }
            },
        ) { item ->
            when (item) {
                is HourlyItem.Weather -> WeatherCellSlot(item)
                is HourlyItem.Sunrise -> HourlyCell(
                    label = item.time,
                    icon = {
                        WeatherSymbol(
                            modifier = Modifier.size(28.dp),
                            symbol = WeatherSymbolCode.CLEARSKY_DAY,
                        )
                    },
                    value = stringResource(R.string.home_sunrise),
                    description = stringResource(R.string.cd_sunrise_at, item.time),
                )

                is HourlyItem.Sunset -> HourlyCell(
                    label = item.time,
                    icon = {
                        WeatherSymbol(
                            modifier = Modifier.size(28.dp),
                            symbol = WeatherSymbolCode.CLEARSKY_NIGHT,
                        )
                    },
                    value = stringResource(R.string.home_sunset),
                    description = stringResource(R.string.cd_sunset_at, item.time),
                )
            }
        }
    }
}

@Composable
private fun WeatherCellSlot(item: HourlyItem.Weather) {
    val isNow = item.label == "now"
    val label = if (isNow) stringResource(R.string.now) else item.label.padStart(2, '0')
    val symbolName = item.weatherSymbol
        ?.let { stringResource(it.displayNameRes()) }
        ?: stringResource(R.string.weather_symbol_unknown)
    val cellDescription = if (isNow) {
        stringResource(R.string.cd_hourly_now, item.temperature, symbolName)
    } else {
        stringResource(R.string.cd_hourly_hour, item.label, item.temperature, symbolName)
    }

    HourlyCell(
        label = label,
        icon = {
            if (item.weatherSymbol != null) {
                WeatherSymbol(modifier = Modifier.size(28.dp), symbol = item.weatherSymbol)
            }
        },
        value = stringResource(R.string.format_temperature_degrees, item.temperature.toFloat()),
        description = cellDescription,
    )
}

@Composable
private fun HourlyCell(
    label: String,
    icon: @Composable () -> Unit,
    value: String,
    description: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .semantics(mergeDescendants = true) {
                contentDescription = description
            },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = AppTheme.weather.onCard,
        )

        icon()

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = AppTheme.weather.onCard,
        )
    }
}
