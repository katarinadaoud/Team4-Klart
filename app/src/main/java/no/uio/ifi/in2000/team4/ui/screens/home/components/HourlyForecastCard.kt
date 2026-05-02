package no.uio.ifi.in2000.team4.ui.screens.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.screens.home.HourlyItem
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

private val HEADER_HEIGHT = 45.dp

@Composable
internal fun HourlyForecastCard(
    hourlyItems: List<HourlyItem>,
    headerPushPx: Float,
    headerAlpha: Float = 1f,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = StickyCardShape(topInsetPx = headerPushPx),
        color = AppTheme.weather.cardBackground
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HourlyRow(items = hourlyItems)
            HourlyHeader(headerPushPx = headerPushPx, headerAlpha = headerAlpha)
        }
    }
}

@Composable
private fun HourlyRow(items: List<HourlyItem>) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = HEADER_HEIGHT)
            .background(AppTheme.weather.cardBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items(
            items = items,
            key = { item ->
                when (item) {
                    is HourlyItem.Weather -> "w-${item.label}"
                    is HourlyItem.Sunrise -> "sr-${item.time}"
                    is HourlyItem.Sunset -> "ss-${item.time}"
                }
            }
        ) { item ->
            when (item) {
                is HourlyItem.Weather -> WeatherCellSlot(item)
                is HourlyItem.Sunset -> SunEventCell(
                    label = item.time,
                    title = stringResource(R.string.home_sunset),
                    isSunset = true,
                    cellDescription = stringResource(R.string.cd_sunset_at, item.time)
                )
                is HourlyItem.Sunrise -> SunEventCell(
                    label = item.time,
                    title = stringResource(R.string.home_sunrise),
                    isSunset = false,
                    cellDescription = stringResource(R.string.cd_sunrise_at, item.time)
                )
            }
        }
    }
}

@Composable
private fun WeatherCellSlot(item: HourlyItem.Weather) {
    val isNow = item.label == "now"
    val label = if (isNow) stringResource(R.string.now) else item.label
    val symbolName = item.weatherSymbol
        ?.let { stringResource(it.displayNameRes()) }
        ?: stringResource(R.string.weather_symbol_unknown)
    val cellDescription = if (isNow) {
        stringResource(R.string.cd_hourly_now, item.temperature, symbolName)
    } else {
        stringResource(R.string.cd_hourly_hour, item.label, item.temperature, symbolName)
    }
    HourlyWeatherCell(
        hour = label,
        temperature = "${item.temperature}°",
        weatherSymbol = item.weatherSymbol,
        cellDescription = cellDescription
    )
}

@Composable
private fun HourlyHeader(headerPushPx: Float, headerAlpha: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { translationY = headerPushPx }
            .background(AppTheme.weather.cardBackground)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .alpha(headerAlpha)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 12.dp
                )
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = AppTheme.weather.onCardMuted,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.home_24_hour_forecast),
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.weather.onCardMuted,
                    letterSpacing = 0.5.sp
                )
            )
        }
        HorizontalDivider(
            color = AppTheme.weather.divider,
            thickness = 0.5.dp,
            modifier = Modifier.alpha(headerAlpha)
        )
    }
}

@Composable
private fun HourlyWeatherCell(
    hour: String,
    temperature: String,
    weatherSymbol: WeatherSymbolCode?,
    cellDescription: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(44.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = cellDescription
            }
    ) {
        Text(
            text = hour,
            style = TextStyle(fontSize = 14.sp, color = AppTheme.weather.onCardMuted),
            textAlign = TextAlign.Center
        )
        if (weatherSymbol != null) {
            WeatherSymbol(
                modifier = Modifier.size(28.dp),
                symbol = weatherSymbol
            )
        }
        Text(
            text = temperature,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = AppTheme.weather.onCard
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SunEventCell(
    label: String,
    title: String,
    isSunset: Boolean,
    cellDescription: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(52.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = cellDescription
            }
    ) {
        Text(
            text = label,
            style = TextStyle(fontSize = 14.sp, color = AppTheme.weather.onCardMuted),
            textAlign = TextAlign.Center
        )
        SunsetIcon(
            isSunset = isSunset,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = title,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = AppTheme.weather.onCardMuted
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SunsetIcon(
    isSunset: Boolean,
    modifier: Modifier = Modifier,
) {
    val sunColor = AppTheme.weather.sunYellow
    val arrowColor = AppTheme.weather.onCard
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sunRadius = w * 0.22f
        val sunCenterX = w / 2f
        val sunCenterY = h * 0.65f

        drawArc(
            color = sunColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(sunCenterX - sunRadius, sunCenterY - sunRadius),
            size = Size(sunRadius * 2, sunRadius * 2)
        )

        drawLine(
            color = sunColor,
            start = Offset(w * 0.15f, sunCenterY),
            end = Offset(w * 0.85f, sunCenterY),
            strokeWidth = 1.5f
        )

        val rayLength = w * 0.10f
        val rayStart = sunRadius + w * 0.04f
        val rayAngles = listOf(-135f, -90f, -45f)
        for (angle in rayAngles) {
            val rad = Math.toRadians(angle.toDouble())
            val sx = sunCenterX + rayStart * kotlin.math.cos(rad).toFloat()
            val sy = sunCenterY + rayStart * kotlin.math.sin(rad).toFloat()
            val ex = sunCenterX + (rayStart + rayLength) * kotlin.math.cos(rad).toFloat()
            val ey = sunCenterY + (rayStart + rayLength) * kotlin.math.sin(rad).toFloat()
            drawLine(
                color = sunColor,
                start = Offset(sx, sy),
                end = Offset(ex, ey),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )
        }

        val arrowCenterX = sunCenterX
        val arrowEdge = sunCenterY - sunRadius - w * 0.04f
        val arrowFar = h * 0.08f
        val chevronSize = w * 0.08f

        if (isSunset) {
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX, arrowFar),
                end = Offset(arrowCenterX, arrowEdge),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX - chevronSize, arrowEdge - chevronSize),
                end = Offset(arrowCenterX, arrowEdge),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX + chevronSize, arrowEdge - chevronSize),
                end = Offset(arrowCenterX, arrowEdge),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
        } else {
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX, arrowEdge),
                end = Offset(arrowCenterX, arrowFar),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX - chevronSize, arrowFar + chevronSize),
                end = Offset(arrowCenterX, arrowFar),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX + chevronSize, arrowFar + chevronSize),
                end = Offset(arrowCenterX, arrowFar),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
        }
    }
}
