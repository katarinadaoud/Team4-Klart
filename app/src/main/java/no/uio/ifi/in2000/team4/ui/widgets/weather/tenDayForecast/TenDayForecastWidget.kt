package no.uio.ifi.in2000.team4.ui.widgets.weather.tenDayForecast

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebaslogen.resaca.hilt.hiltViewModelScoped
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.data.weather.useCase.DailyForecast
import no.uio.ifi.in2000.team4.ui.widgets.WidgetFrame
import java.time.LocalDate
import java.time.format.TextStyle as JavaTextStyle
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.clearAndSetSemantics

@Composable
fun TenDayForecastWidget(
    modifier: Modifier = Modifier,
    key: String,
) {
    val viewModel: TenDayForecastViewModel = hiltViewModelScoped(key)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WidgetFrame(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TenDayForecastHeader()
            Spacer(Modifier.height(12.dp))
            TenDayForecastWidgetContent(
                days = uiState.days,
                currentTemp = uiState.currentTemp,
            )
        }
    }
}

@Composable
private fun TenDayForecastHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.CalendarMonth,
            contentDescription = null,
            tint = AppTheme.weather.onCardMuted,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = stringResource(R.string.home_10_day_forecast),
            style = MaterialTheme.typography.labelMedium,
            color = AppTheme.weather.onCardMuted,
        )
    }
}

@Composable
fun TenDayForecastWidgetContent(
    days: List<DailyForecast>,
    currentTemp: Int?,
    modifier: Modifier = Modifier,
) {
    val displayDays = days.take(10)
    val globalLow = displayDays.minOfOrNull { it.lowTemp } ?: 0
    val globalHigh = displayDays.maxOfOrNull { it.highTemp } ?: 1

    if(displayDays.isEmpty()) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(AppTheme.weather.onCardBackground)
                .fillMaxWidth()
                .height(500.dp)
        )

        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        displayDays.forEachIndexed { index, daily ->
            DailyForecastRow(
                daily = daily,
                isToday = daily.date == LocalDate.now(),
                globalLow = globalLow,
                globalHigh = globalHigh,
                currentTemp = currentTemp,
            )
            if (index < displayDays.lastIndex) {
                HorizontalDivider(color = AppTheme.weather.divider, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun DailyForecastRow(
    daily: DailyForecast,
    isToday: Boolean,
    globalLow: Int,
    globalHigh: Int,
    currentTemp: Int?,
    modifier: Modifier = Modifier,
) {
    val locale = LocalLocale.current.platformLocale
    val dayLabel = if (isToday) {
        stringResource(R.string.home_today)
    } else {
        daily.date.dayOfWeek.getDisplayName(JavaTextStyle.SHORT, locale)
            .replaceFirstChar { it.uppercase() }
    }
    val dayLabelAccessible = if (isToday) {
        stringResource(R.string.home_today)
    } else {
        daily.date.dayOfWeek.getDisplayName(JavaTextStyle.FULL, locale)
            .replaceFirstChar { it.uppercase() }
    }
    val symbolName = daily.weatherSymbol
        ?.let { stringResource(it.displayNameRes()) }
        ?: stringResource(R.string.weather_symbol_unknown)
    val rowDescription = if (daily.maxGust != null) {
        stringResource(
            R.string.cd_daily_forecast,
            dayLabelAccessible,
            daily.lowTemp,
            daily.highTemp,
            daily.maxGust,
            symbolName,
        )
    } else {
        stringResource(
            R.string.cd_daily_forecast_no_wind,
            dayLabelAccessible,
            daily.lowTemp,
            daily.highTemp,
            symbolName,
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clearAndSetSemantics {
                contentDescription = rowDescription
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dayLabel,
            style = MaterialTheme.typography.bodyLarge,
            color = AppTheme.weather.onCard,
            modifier = Modifier.width(64.dp),
        )

        Spacer(Modifier.width(4.dp))

        if (daily.weatherSymbol != null) {
            WeatherSymbol(
                modifier = Modifier.size(28.dp),
                symbol = daily.weatherSymbol,
            )
        } else {
            Spacer(Modifier.size(28.dp))
        }

        Spacer(Modifier.width(4.dp))

        if (daily.maxGust != null && daily.maxGust >= 10.0) {
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Filled.Air,
                contentDescription = null,
                tint = AppTheme.weather.onCardMuted,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = stringResource(R.string.home_wind_speed_short, daily.maxGust),
                style = MaterialTheme.typography.bodyMedium,
                color = AppTheme.weather.onCardMuted,
                modifier = Modifier.width(48.dp),
            )
        }

        Spacer(Modifier.weight(1f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.format_temperature_degrees, daily.lowTemp.toFloat()),
                style = MaterialTheme.typography.bodyLarge,
                color = AppTheme.weather.onCardMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.width(25.dp)
            )

            TemperatureBar(
                lowTemp = daily.lowTemp,
                highTemp = daily.highTemp,
                globalLow = globalLow,
                globalHigh = globalHigh,
                currentTemp = if (isToday) currentTemp else null,
                modifier = Modifier
                    .width(80.dp)
                    .height(4.dp),
            )

            Text(
                text = stringResource(R.string.format_temperature_degrees, daily.highTemp.toFloat()),
                style = MaterialTheme.typography.bodyLarge,
                color = AppTheme.weather.onCard,
                textAlign = TextAlign.End,
                modifier = Modifier.width(26.dp),
            )
        }
    }
}

@Composable
private fun TemperatureBar(
    lowTemp: Int,
    highTemp: Int,
    globalLow: Int,
    globalHigh: Int,
    currentTemp: Int?,
    modifier: Modifier = Modifier,
) {
    val range = (globalHigh - globalLow).toFloat().coerceAtLeast(1f)
    val startPercent = ((lowTemp - globalLow) / range).coerceIn(0f, 1f)
    val endPercent = ((highTemp - globalLow) / range).coerceIn(0f, 1f)

    val dotBackground = AppTheme.weather.cardBackground
    val dotColor = AppTheme.weather.onCard
    val backgroundColor = AppTheme.weather.onCardBackground
    val trackColor = AppTheme.weather.precipitationFill

    val rounded = CornerRadius(100f, 100f)

    Canvas(modifier = modifier.fillMaxWidth()) {
        val w = size.width
        val h = size.height

        drawRoundRect(color = backgroundColor, size = Size(w, h), cornerRadius = rounded)

        val start = startPercent * w
        val end = endPercent * w

        if (end > start) {
            clipPath(
                Path().apply {
                    addRoundRect(RoundRect(0f, 0f, w, h, rounded))
                },
            ) {
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(start, 0f),
                    size = Size(end - start, h),
                    cornerRadius = rounded,
                )
            }
        }

        if (currentTemp != null) {
            val currentPercent = ((currentTemp - globalLow) / range).coerceIn(0f, 1f)

            val dotRadius = (h / 2f) + 3
            val dotX = (currentPercent * w).coerceIn(dotRadius, w - dotRadius)
            val dotY = h / 2f

            drawCircle(color = dotColor, radius = dotRadius, center = Offset(dotX, dotY))
            drawCircle(
                color = dotBackground,
                radius = dotRadius,
                center = Offset(dotX, dotY),
                style = Stroke(width = 2.dp.toPx()),
            )
        }
    }
}
