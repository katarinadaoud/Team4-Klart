package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import no.uio.ifi.in2000.team4.ui.screens.home.components.PrecipitationCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.TenDayForecastCard
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

private const val WEATHER_HEADER_KEY = "weather_header"

private val LOCATION_SUMMARY_HEIGHT = 72.dp
private val CARD_CORNER_RADIUS = 18.dp

/**
 * Card clip shape whose rounded TOP corners follow the visible top edge of a sticky
 * card as it gets pushed up. `topInsetPx` is the amount of the card that has been
 * scrolled above the LazyColumn content area; rounded top corners are placed at that y.
 */
private class StickyCardShape(
    private val topInsetPx: Float,
    private val cornerRadius: androidx.compose.ui.unit.Dp = CARD_CORNER_RADIUS,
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

@OptIn(ExperimentalFoundationApi::class)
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

    val skyColors = AppTheme.weather.skyGradient
    var outerY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { outerY = it.positionInRoot().y }
            .background(Brush.verticalGradient(colors = skyColors))
    ) {
        val parentHeightPx = with(LocalDensity.current) { maxHeight.toPx() }

        if (uiState.isLoading && uiState.currentTemp == null) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = AppTheme.weather.onCard
            )
        } else {
            val listState = rememberLazyListState()

            val heroFadeProgress by remember {
                derivedStateOf {
                    val headerItem = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == WEATHER_HEADER_KEY }
                    if (headerItem == null) {
                        if (listState.firstVisibleItemIndex > 1) 1f else 0f
                    } else {
                        (-headerItem.offset.toFloat() / headerItem.size.toFloat()).coerceIn(0f, 1f)
                    }
                }
            }
            val locationSummaryAlpha by remember {
                derivedStateOf { (heroFadeProgress * 2f).coerceIn(0f, 1f) }
            }
            val topPadding by remember {
                derivedStateOf { LOCATION_SUMMARY_HEIGHT * locationSummaryAlpha }
            }
            val hourlyPushPx by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "hourly" }
                    if (info == null) 0f
                    else (-info.offset).toFloat().coerceAtLeast(0f)
                }
            }
            val dailyPushPx by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "daily" }
                    if (info == null) 0f
                    else (-info.offset).toFloat().coerceAtLeast(0f)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(top = topPadding, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item(key = "city") {
                    Spacer(Modifier.height(16.dp))
                    Box(modifier = Modifier.alpha(1f - heroFadeProgress)) {
                        CitySelector(
                            cityName = uiState.locationName
                                ?: stringResource(R.string.default_location_name),
                            onClick = { placeSearchActive = true }
                        )
                    }
                }

                item(key = WEATHER_HEADER_KEY) {
                    Box(modifier = Modifier.alpha(1f - heroFadeProgress)) {
                        CurrentWeatherHeader(
                            temperature = uiState.currentTemp,
                            weatherSymbol = uiState.weatherSymbol,
                            highTemp = uiState.highTemp,
                            lowTemp = uiState.lowTemp
                        )
                    }
                }

                item(key = "hourly_spacer") {
                    Spacer(Modifier.height(32.dp))
                }

                stickyHeader(key = "hourly") {
                    StickyGradientBox(
                        skyColors = skyColors,
                        outerY = outerY,
                        parentHeightPx = parentHeightPx,
                    ) {
                        HourlyForecastCard(
                            weatherSymbol = uiState.weatherSymbol,
                            windSpeed = uiState.currentWindSpeed,
                            humidity = uiState.currentHumidity,
                            hourlyItems = uiState.hourlyItems,
                            headerPushPx = hourlyPushPx,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }
                }

                item(key = "daily_spacer") {
                    Spacer(Modifier.height(32.dp))
                }

                stickyHeader(key = "daily") {
                    StickyGradientBox(
                        skyColors = skyColors,
                        outerY = outerY,
                        parentHeightPx = parentHeightPx,
                    ) {
                        TenDayForecastCard(
                            dailyForecast = uiState.dailyForecast,
                            headerPushPx = dailyPushPx,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }
                }

                item(key = "precipitation_spacer") {
                    Spacer(Modifier.height(32.dp))
                }

                stickyHeader(key = "precipitation") {
                    StickyGradientBox(
                        skyColors = skyColors,
                        outerY = outerY,
                        parentHeightPx = parentHeightPx,
                    ) {
                        PrecipitationCard(
                            precipitation = uiState.precipitationNowcast,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }
                }
            }

            PinnedLocationSummary(
                cityName = uiState.locationName
                    ?: stringResource(R.string.default_location_name),
                temperature = uiState.currentTemp,
                weatherSymbol = uiState.weatherSymbol,
                alpha = locationSummaryAlpha,
                skyColors = skyColors,
                parentHeightPx = parentHeightPx,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun StickyGradientBox(
    skyColors: List<Color>,
    outerY: Float,
    parentHeightPx: Float,
    content: @Composable () -> Unit,
) {
    var headerY by remember { mutableFloatStateOf(0f) }
    Box(
        modifier = Modifier
            .onGloballyPositioned { headerY = it.positionInRoot().y - outerY }
            .background(
                Brush.verticalGradient(
                    colors = skyColors,
                    startY = -headerY,
                    endY = parentHeightPx - headerY,
                )
            )
    ) {
        content()
    }
}

@Composable
private fun PinnedLocationSummary(
    cityName: String,
    temperature: Int?,
    weatherSymbol: WeatherSymbolCode?,
    alpha: Float,
    skyColors: List<Color>,
    parentHeightPx: Float,
    modifier: Modifier = Modifier
) {
    val description = weatherSymbol?.let { stringResource(it.displayNameRes()) }
    val tempText = temperature?.let { "$it°" } ?: ""
    val summary = listOfNotNull(
        cityName.takeIf { it.isNotBlank() },
        tempText.takeIf { it.isNotBlank() },
        description
    ).joinToString("  ·  ")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(LOCATION_SUMMARY_HEIGHT)
            .alpha(alpha)
            .background(
                Brush.verticalGradient(
                    colors = skyColors,
                    startY = 0f,
                    endY = parentHeightPx,
                )
            )
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = summary,
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppTheme.weather.onCard
            )
        )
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
        color = AppTheme.weather.cardBackground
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
                    color = AppTheme.weather.onCard
                )
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = stringResource(R.string.cd_search_locations),
                tint = AppTheme.weather.onCard,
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
                color = AppTheme.weather.onCard
            )
        )

        if (weatherSymbol != null) {
            Text(
                text = stringResource(weatherSymbol.displayNameRes()),
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.weather.onCard
                )
            )
        }

        if (highTemp != null && lowTemp != null) {
            Text(
                text = stringResource(R.string.home_high_low, highTemp, lowTemp),
                style = TextStyle(
                    fontSize = 16.sp,
                    color = AppTheme.weather.onCardMuted
                )
            )
        }
    }
}

@Composable
private fun HourlyForecastCard(
    weatherSymbol: WeatherSymbolCode?,
    windSpeed: Double?,
    humidity: Double?,
    hourlyItems: List<HourlyItem>,
    headerPushPx: Float,
    modifier: Modifier = Modifier
) {
    val headerHeight = 45.dp
    Surface(
        modifier = modifier,
        shape = StickyCardShape(topInsetPx = headerPushPx),
        color = AppTheme.weather.cardBackground
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = headerHeight)
                    .background(AppTheme.weather.cardBackground),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(
                    items = hourlyItems,
                    key = { item ->
                        when (item) {
                            is HourlyItem.Weather -> "w-${item.label}"
                            is HourlyItem.Sunrise -> "sr-${item.time}"
                            is HourlyItem.Sunset -> "ss-${item.time}"
                        }
                    }
                ) { item ->
                    when (item) {
                        is HourlyItem.Weather -> {
                            val label = if (item.label == "now") {
                                stringResource(R.string.now)
                            } else {
                                item.label
                            }
                            val symbolName = item.weatherSymbol
                                ?.let { stringResource(it.displayNameRes()) }
                                ?: stringResource(R.string.weather_symbol_unknown)
                            val cellDescription = if (item.label == "now") {
                                stringResource(
                                    R.string.cd_hourly_now,
                                    item.temperature,
                                    symbolName
                                )
                            } else {
                                stringResource(
                                    R.string.cd_hourly_hour,
                                    item.label,
                                    item.temperature,
                                    symbolName
                                )
                            }
                            HourlyWeatherCell(
                                hour = label,
                                temperature = "${item.temperature}°",
                                weatherSymbol = item.weatherSymbol,
                                cellDescription = cellDescription
                            )
                        }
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

                HorizontalDivider(color = AppTheme.weather.divider, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun HourlyWeatherCell(
    hour: String,
    temperature: String,
    weatherSymbol: WeatherSymbolCode?,
    cellDescription: String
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
    cellDescription: String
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
    modifier: Modifier = Modifier
) {
    val sunColor = AppTheme.weather.sunYellow
    val arrowColor = AppTheme.weather.onCard
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sunRadius = w * 0.22f
        val sunCenterX = w / 2f
        val sunCenterY = h * 0.65f

        // Sun half-circle
        drawArc(
            color = sunColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(sunCenterX - sunRadius, sunCenterY - sunRadius),
            size = Size(sunRadius * 2, sunRadius * 2)
        )

        // Horizon line
        drawLine(
            color = sunColor,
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
                color = sunColor,
                start = Offset(sx, sy),
                end = Offset(ex, ey),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )
        }

        // Arrow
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
