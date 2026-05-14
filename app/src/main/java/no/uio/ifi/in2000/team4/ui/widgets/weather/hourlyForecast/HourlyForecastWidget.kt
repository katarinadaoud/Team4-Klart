package no.uio.ifi.in2000.team4.ui.widgets.weather.hourlyForecast

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebaslogen.resaca.hilt.hiltViewModelScoped
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.data.weather.useCase.HourlyItem
import no.uio.ifi.in2000.team4.ui.widgets.WidgetFrame

@Composable
fun HourlyForecastWidget(
    modifier: Modifier = Modifier,
    key: String,
) {
    val viewModel: HourlyForecastViewModel = hiltViewModelScoped(key)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WidgetFrame(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HourlyForecastHeader()
            Spacer(Modifier.height(12.dp))

            if(uiState.items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.weather.onCardBackground)
                        .fillMaxWidth()
                        .height(80.dp)
                )
            } else {
                HourlyForecastWidgetContent(items = uiState.items)
            }
        }
    }
}

@Composable
private fun HourlyForecastHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            tint = AppTheme.weather.onCardMuted,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = stringResource(R.string.home_24_hour_forecast),
            style = MaterialTheme.typography.labelMedium,
            color = AppTheme.weather.onCardMuted,
        )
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
                        Image(
                            modifier = Modifier.size(28.dp),
                            painter = painterResource(R.drawable.klart_sunrise),
                            contentDescription = stringResource(R.string.home_sunrise)
                        )
                    },
                    value = stringResource(R.string.home_sunrise),
                    description = stringResource(R.string.cd_sunrise_at, item.time),
                )

                is HourlyItem.Sunset -> HourlyCell(
                    label = item.time,
                    icon = {
                        Image(
                            modifier = Modifier.size(28.dp),
                            painter = painterResource(R.drawable.klart_sunset),
                            contentDescription = stringResource(R.string.home_sunset )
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
            .clearAndSetSemantics {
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
