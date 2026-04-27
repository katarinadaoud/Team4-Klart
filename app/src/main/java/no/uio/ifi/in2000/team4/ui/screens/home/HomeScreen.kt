package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.components.placesearch.PlaceSearchModal
import java.time.LocalDate
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

private val GradientTop = Color(0xFF0579CB)
private val GradientMidTop = Color(0xFF1C7CBB)
private val GradientMidBottom = Color(0xFF60AFED)
private val GradientBottom = Color(0xFF76BCF3)

private val CardBackground = Color(0xFF0F5A98)
private val TextWhite = Color.White
private val TextWhite70 = Color(0xB3FFFFFF)
private val TextWhite50 = Color(0x80FFFFFF)
private val DividerColor = Color(0x1CFFFFFF)
private val SunYellow = Color(0xFFFFCC00)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var placeSearchActive by remember { mutableStateOf(false) }

    if (placeSearchActive) {
        PlaceSearchModal(
            onDismissRequest = { placeSearchActive = false },
            onPlaceSelect = { place ->
                viewModel.setLocation(place.coordinates)
                placeSearchActive = false
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        GradientTop,
                        GradientMidTop,
                        GradientMidBottom,
                        GradientBottom
                    )
                )
            )
    ) {
        if (uiState.isLoading && uiState.currentTemp == null) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = TextWhite
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(Modifier.height(16.dp))
                    CitySelector(
                        cityName = uiState.locationName
                            ?: stringResource(R.string.default_location_name),
                        onClick = { placeSearchActive = true }
                    )
                }

                item {
                    CurrentWeatherHeader(
                        temperature = uiState.currentTemp,
                        weatherSymbol = uiState.weatherSymbol,
                        highTemp = uiState.highTemp,
                        lowTemp = uiState.lowTemp
                    )
                }

                item {
                    Spacer(Modifier.height(16.dp))
                    SummaryAndHourlyCard(
                        weatherSymbol = uiState.weatherSymbol,
                        windSpeed = uiState.currentWindSpeed,
                        humidity = uiState.currentHumidity,
                        hourlyItems = uiState.hourlyItems,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }

                item {
                    Spacer(Modifier.height(16.dp))
                    TenDayForecastCard(
                        dailyForecast = uiState.dailyForecast,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CitySelector(
    cityName: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = CardBackground
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = cityName,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWhite
                )
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = stringResource(R.string.cd_search_locations),
                tint = TextWhite,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CurrentWeatherHeader(
    temperature: Int?,
    weatherSymbol: WeatherSymbolCode?,
    highTemp: Int?,
    lowTemp: Int?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Text(
            text = temperature?.let { "$it°" } ?: "--°",
            style = TextStyle(
                fontSize = 96.sp,
                fontWeight = FontWeight.Thin,
                color = TextWhite
            )
        )

        if (weatherSymbol != null) {
            Text(
                text = stringResource(weatherSymbol.displayNameRes()),
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextWhite
                )
            )
        }

        if (highTemp != null && lowTemp != null) {
            Text(
                text = stringResource(R.string.home_high_low, highTemp, lowTemp),
                style = TextStyle(
                    fontSize = 16.sp,
                    color = TextWhite70
                )
            )
        }
    }
}

@Composable
private fun SummaryAndHourlyCard(
    weatherSymbol: WeatherSymbolCode?,
    windSpeed: Double?,
    humidity: Double?,
    hourlyItems: List<HourlyItem>,
    modifier: Modifier = Modifier
) {
    val description = weatherSymbol?.let { stringResource(it.displayNameRes()) }
        ?: stringResource(R.string.weather_symbol_unknown)

    val details = buildList {
        add(description)
        if (windSpeed != null) {
            add(stringResource(R.string.home_summary_wind, windSpeed))
        }
        if (humidity != null) {
            add(stringResource(R.string.home_summary_humidity, humidity.toInt()))
        }
    }.joinToString(". ") + "."

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = CardBackground
    ) {
        Column {
            Text(
                text = details,
                modifier = Modifier.padding(16.dp),
                style = TextStyle(
                    fontSize = 14.sp,
                    color = TextWhite,
                    lineHeight = 20.sp
                )
            )

            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(hourlyItems) { item ->
                    when (item) {
                        is HourlyItem.Weather -> {
                            val label = if (item.label == "now") {
                                stringResource(R.string.now)
                            } else {
                                item.label
                            }
                            HourlyWeatherCell(
                                hour = label,
                                temperature = "${item.temperature}°",
                                weatherSymbol = item.weatherSymbol
                            )
                        }
                        is HourlyItem.Sunset -> SunEventCell(
                            label = item.time,
                            title = stringResource(R.string.home_sunset),
                            isSunset = true
                        )
                        is HourlyItem.Sunrise -> SunEventCell(
                            label = item.time,
                            title = stringResource(R.string.home_sunrise),
                            isSunset = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyWeatherCell(
    hour: String,
    temperature: String,
    weatherSymbol: WeatherSymbolCode?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.width(44.dp)
    ) {
        Text(
            text = hour,
            style = TextStyle(fontSize = 14.sp, color = TextWhite70),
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
                color = TextWhite
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SunEventCell(
    label: String,
    title: String,
    isSunset: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.width(52.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(fontSize = 14.sp, color = TextWhite70),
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
                color = TextWhite70
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SunsetIcon(
    isSunset: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sunRadius = w * 0.22f
        val sunCenterX = w / 2f
        val sunCenterY = h * 0.65f

        // Sun half-circle
        drawArc(
            color = SunYellow,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(sunCenterX - sunRadius, sunCenterY - sunRadius),
            size = Size(sunRadius * 2, sunRadius * 2)
        )

        // Horizon line
        drawLine(
            color = SunYellow,
            start = Offset(w * 0.15f, sunCenterY),
            end = Offset(w * 0.85f, sunCenterY),
            strokeWidth = 1.5f
        )

        // Sun rays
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
                color = SunYellow,
                start = Offset(sx, sy),
                end = Offset(ex, ey),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )
        }

        // Arrow
        val arrowColor = Color.White
        val arrowCenterX = sunCenterX
        if (isSunset) {
            // Down arrow replacing the top-center ray
            val arrowTop = h * 0.08f
            val arrowBottom = sunCenterY - sunRadius - w * 0.04f
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX, arrowTop),
                end = Offset(arrowCenterX, arrowBottom),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            val chevronSize = w * 0.08f
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX - chevronSize, arrowBottom - chevronSize),
                end = Offset(arrowCenterX, arrowBottom),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX + chevronSize, arrowBottom - chevronSize),
                end = Offset(arrowCenterX, arrowBottom),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
        } else {
            // Up arrow for sunrise
            val arrowBottom = sunCenterY - sunRadius - w * 0.04f
            val arrowTop = h * 0.08f
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX, arrowBottom),
                end = Offset(arrowCenterX, arrowTop),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            val chevronSize = w * 0.08f
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX - chevronSize, arrowTop + chevronSize),
                end = Offset(arrowCenterX, arrowTop),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = arrowColor,
                start = Offset(arrowCenterX + chevronSize, arrowTop + chevronSize),
                end = Offset(arrowCenterX, arrowTop),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun TenDayForecastCard(
    dailyForecast: List<DailyForecast>,
    modifier: Modifier = Modifier
) {
    val displayDays = dailyForecast.take(10)
    val globalLow = displayDays.minOfOrNull { it.lowTemp } ?: 0
    val globalHigh = displayDays.maxOfOrNull { it.highTemp } ?: 1

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = CardBackground
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = TextWhite70,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.home_10_day_forecast),
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhite70,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

            displayDays.forEachIndexed { index, daily ->
                DailyForecastRow(
                    daily = daily,
                    isToday = daily.date == LocalDate.now(),
                    globalLow = globalLow,
                    globalHigh = globalHigh,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                if (index < displayDays.lastIndex) {
                    HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
                }
            }

            Spacer(Modifier.height(8.dp))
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dayLabel,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextWhite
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
                tint = TextWhite50,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.home_wind_speed_short, daily.windSpeed),
                style = TextStyle(fontSize = 13.sp, color = TextWhite50),
                modifier = Modifier.width(48.dp)
            )
        } else {
            Spacer(Modifier.width(62.dp))
        }

        Spacer(Modifier.weight(1f))

        Text(
            text = "${daily.lowTemp}°",
            style = TextStyle(fontSize = 16.sp, color = TextWhite50),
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
                color = TextWhite
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp)
        )
    }
}

private val BarGradientColors = listOf(
    Color(0xFF06E2D0), // teal
    Color(0xFFFFD900)  // yellow
)

@Composable
private fun TemperatureBar(
    lowTemp: Int,
    highTemp: Int,
    globalLow: Int,
    globalHigh: Int,
    modifier: Modifier = Modifier
) {
    val range = (globalHigh - globalLow).coerceAtLeast(1)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cornerRadius = h / 2f

        // Track background
        drawRoundRect(
            color = Color.White.copy(alpha = 0.15f),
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
                colors = BarGradientColors,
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
            color = Color.White,
            radius = h * 0.55f,
            center = Offset(markerX, h / 2f)
        )
        // Use the gradient color at the marker position for the inner fill
        val markerFraction = (markerX / w).coerceIn(0f, 1f)
        val markerColor = interpolateGradientColor(BarGradientColors, markerFraction)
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
