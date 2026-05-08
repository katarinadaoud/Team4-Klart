package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.spacing
import java.time.Instant

@Composable
fun UiText.asString(): String {
    return when (this) {
        is UiText.DynamicString -> this.value
        is UiText.StringResource -> stringResource(id = this.resId, *this.args.toTypedArray())
    }
}

class DayForecastWidget : Widget {
    override val name = "24 Hour Forecast"
    override val id = "forecast.day"
    override val size = WidgetSize.TwoByOne

    @Composable
    override fun Content(
        modifier: Modifier,
        location: Coordinates,
        referenceTime: Instant,
    ) {
        View(modifier, location, referenceTime)
    }

    @Composable
    fun View(
        modifier: Modifier,
        location: Coordinates,
        referenceTime: Instant,
        viewModel: DayForecastWidgetViewModel = hiltViewModel()
    ) {
        val timelineState by viewModel.timelineState.collectAsStateWithLifecycle()

        LaunchedEffect(location, referenceTime) {
            viewModel.updateParams(location, referenceTime)
        }

        when (val result = timelineState) {
            is QueryState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MaterialTheme.spacing.cardPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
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

            is QueryState.Success -> {
                LazyRow(
                    modifier = modifier,
                    contentPadding = PaddingValues(MaterialTheme.spacing.cardPadding),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.cardGap)
                ) {
                    items(items = result.data, key = { it.id }) { item ->
                        val topString = item.topText.asString()
                        val bottomString = item.bottomText.asString()

                        TimelineCell(
                            topText = topString,
                            bottomText = bottomString,
                            icon = {
                                TimelineIcon(
                                    iconType = item.icon,
                                    contentDescription = bottomString,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineCell(
    topText: String,
    bottomText: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Column(
        modifier = modifier.width(56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = topText,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        icon()

        Text(
            text = bottomText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TimelineIcon(
    iconType: IconType,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    when (iconType) {
        is IconType.Weather -> {
            if (iconType.symbolCode.isNotEmpty()) {
                WeatherSymbol(
                    modifier = modifier,
                    symbol = WeatherSymbolCode.valueOf(iconType.symbolCode)
                )
            }
        }

        is IconType.Sunrise -> {
            Icon(
                imageVector = Icons.Filled.WbSunny,
                contentDescription = contentDescription,
                modifier = modifier,
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        is IconType.Sunset -> {
            Icon(
                imageVector = Icons.Filled.WbTwilight,
                contentDescription = contentDescription,
                modifier = modifier,
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}