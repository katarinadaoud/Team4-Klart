package no.uio.ifi.in2000.team4.ui.screens.home.components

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.screens.home.DailyForecast
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import java.time.LocalDate
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

private class TenDayStickyCardShape(
    private val topInsetPx: Float,
    private val cornerRadius: androidx.compose.ui.unit.Dp = 18.dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val r = with(density) { cornerRadius.toPx() }
        val w = size.width
        val h = size.height
        val topY = topInsetPx.coerceIn(0f, (h - 2f * r).coerceAtLeast(0f))
        val path = Path().apply {
            moveTo(r, topY)
            lineTo(w - r, topY)
            arcTo(
                rect = Rect(w - 2f * r, topY, w, topY + 2f * r),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(w, h - r)
            arcTo(
                rect = Rect(w - 2f * r, h - 2f * r, w, h),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(r, h)
            arcTo(
                rect = Rect(0f, h - 2f * r, 2f * r, h),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(0f, topY + r)
            arcTo(
                rect = Rect(0f, topY, 2f * r, topY + 2f * r),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
internal fun TenDayForecastCard(
    dailyForecast: List<DailyForecast>,
    headerPushPx: Float = 0f,
    modifier: Modifier = Modifier
) {
    val displayDays = dailyForecast.take(10)
    val globalLow = displayDays.minOfOrNull { it.lowTemp } ?: 0
    val globalHigh = displayDays.maxOfOrNull { it.highTemp } ?: 1

    val headerHeight = 45.dp
    Surface(
        modifier = modifier,
        shape = TenDayStickyCardShape(topInsetPx = headerPushPx),
        color = AppTheme.weather.cardBackground
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = headerHeight)
                    .background(AppTheme.weather.cardBackground)
            ) {
                displayDays.forEachIndexed { index, daily ->
                    DailyForecastRow(
                        daily = daily,
                        isToday = daily.date == LocalDate.now(),
                        globalLow = globalLow,
                        globalHigh = globalHigh,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    if (index < displayDays.lastIndex) {
                        HorizontalDivider(color = AppTheme.weather.divider, thickness = 0.5.dp)
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationY = headerPushPx }
                    .background(AppTheme.weather.cardBackground)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 12.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = AppTheme.weather.onCardMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.home_10_day_forecast),
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppTheme.weather.onCardMuted,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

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
    modifier: Modifier = Modifier
) {
    val locale = Locale.getDefault()
    val dayLabel = if (isToday) {
        stringResource(R.string.home_today)
    } else {
        daily.date.dayOfWeek.getDisplayName(JavaTextStyle.SHORT, locale)
            .replaceFirstChar { it.uppercase() } + "."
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
    val rowDescription = if (daily.windSpeed != null) {
        stringResource(
            R.string.cd_daily_forecast,
            dayLabelAccessible,
            daily.lowTemp,
            daily.highTemp,
            daily.windSpeed,
            symbolName
        )
    } else {
        stringResource(
            R.string.cd_daily_forecast_no_wind,
            dayLabelAccessible,
            daily.lowTemp,
            daily.highTemp,
            symbolName
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = rowDescription
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dayLabel,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = AppTheme.weather.onCard
            ),
            modifier = Modifier.width(52.dp)
        )

        if (daily.weatherSymbol != null) {
            WeatherSymbol(
                modifier = Modifier.size(28.dp),
                symbol = daily.weatherSymbol
            )
        } else {
            Spacer(Modifier.size(28.dp))
        }

        Spacer(Modifier.width(8.dp))

        if (daily.windSpeed != null) {
            Icon(
                imageVector = Icons.Filled.Air,
                contentDescription = null,
                tint = AppTheme.weather.onCard.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.home_wind_speed_short, daily.windSpeed),
                style = TextStyle(fontSize = 13.sp, color = AppTheme.weather.onCard.copy(alpha = 0.5f)),
                modifier = Modifier.width(48.dp)
            )
        } else {
            Spacer(Modifier.width(62.dp))
        }

        Spacer(Modifier.weight(1f))

        Text(
            text = "${daily.lowTemp}°",
            style = TextStyle(fontSize = 16.sp, color = AppTheme.weather.onCard.copy(alpha = 0.5f)),
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp)
        )

        Spacer(Modifier.width(6.dp))

        TemperatureBar(
            lowTemp = daily.lowTemp,
            highTemp = daily.highTemp,
            globalLow = globalLow,
            globalHigh = globalHigh,
            modifier = Modifier
                .width(80.dp)
                .height(6.dp)
        )

        Spacer(Modifier.width(6.dp))

        Text(
            text = "${daily.highTemp}°",
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = AppTheme.weather.onCard
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp)
        )
    }
}

@Composable
private fun TemperatureBar(
    lowTemp: Int,
    highTemp: Int,
    globalLow: Int,
    globalHigh: Int,
    modifier: Modifier = Modifier
) {
    val range = (globalHigh - globalLow).coerceAtLeast(1)
    val gradientColors = AppTheme.weather.tempBarGradient
    val onCard = AppTheme.weather.onCard

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cornerRadius = h / 2f

        // Track background
        drawRoundRect(
            color = onCard.copy(alpha = 0.15f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius),
            size = size
        )

        // Filled range
        val startFraction = (lowTemp - globalLow).toFloat() / range
        val endFraction = (highTemp - globalLow).toFloat() / range
        val barStart = w * startFraction
        val barEnd = w * endFraction
        val barWidth = (barEnd - barStart).coerceAtLeast(h)

        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = gradientColors,
                startX = 0f,
                endX = w
            ),
            topLeft = Offset(barStart, 0f),
            size = Size(barWidth, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius)
        )

        // Circle marker at current high position
        val markerX = barEnd.coerceIn(cornerRadius, w - cornerRadius)
        drawCircle(
            color = onCard,
            radius = h * 0.55f,
            center = Offset(markerX, h / 2f)
        )
        // Use the gradient color at the marker position for the inner fill
        val markerFraction = (markerX / w).coerceIn(0f, 1f)
        val markerColor = interpolateGradientColor(gradientColors, markerFraction)
        drawCircle(
            color = markerColor,
            radius = h * 0.35f,
            center = Offset(markerX, h / 2f)
        )
    }
}

private fun interpolateGradientColor(colors: List<Color>, fraction: Float): Color {
    if (colors.size < 2) return colors.firstOrNull() ?: Color.Transparent
    val scaledFraction = fraction * (colors.size - 1)
    val index = scaledFraction.toInt().coerceIn(0, colors.size - 2)
    val localFraction = scaledFraction - index
    return lerp(colors[index], colors[index + 1], localFraction)
}

private fun lerp(a: Color, b: Color, t: Float): Color {
    return Color(
        red = a.red + (b.red - a.red) * t,
        green = a.green + (b.green - a.green) * t,
        blue = a.blue + (b.blue - a.blue) * t,
        alpha = a.alpha + (b.alpha - a.alpha) * t
    )
}
