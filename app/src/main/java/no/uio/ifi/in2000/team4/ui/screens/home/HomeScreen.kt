package no.uio.ifi.in2000.team4.ui.screens.home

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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.components.placesearch.PlaceSearchModal
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCard
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCardVariant
import no.uio.ifi.in2000.team4.ui.screens.home.components.AlertCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.HourlyForecastCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.PrecipitationCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.PrecipitationMapCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.TenDayForecastCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.WindMapCard
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

private const val WEATHER_HEADER_KEY = "weather_header"

private val LOCATION_SUMMARY_HEIGHT = 72.dp

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenWindMap: () -> Unit = {},
    onOpenPrecipitationMap: () -> Unit = {},
    viewModel: HomeScreenViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val location by viewModel.location.collectAsStateWithLifecycle()
    var placeSearchActive by remember { mutableStateOf(false) }
    var selectedAlert by remember { mutableStateOf<WeatherAlert?>(null) }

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
            val windPushPx by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "wind_map" }
                    if (info == null) 0f
                    else (-info.offset).toFloat().coerceAtLeast(0f)
                }
            }
            val precipMapPushPx by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "precip_map" }
                    if (info == null) 0f
                    else (-info.offset).toFloat().coerceAtLeast(0f)
                }
            }
            val alertsPushPx by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "alerts" }
                    if (info == null) 0f
                    else (-info.offset).toFloat().coerceAtLeast(0f)
                }
            }

            // Header alpha for each sticky card. Fades the leaving header out
            // only over the last `fadeDistancePx` of its push — once the next
            // sticky is right at the top — so the cross-fade aligns with the
            // handoff instead of dimming throughout the scroll.
            val fadeDistancePx = with(LocalDensity.current) { 56.dp.toPx() }
            val hourlyHeaderAlpha by remember(fadeDistancePx) {
                derivedStateOf { stickyHeaderAlpha(listState, "hourly", fadeDistancePx) }
            }
            val dailyHeaderAlpha by remember(fadeDistancePx) {
                derivedStateOf { stickyHeaderAlpha(listState, "daily", fadeDistancePx) }
            }
            val windHeaderAlpha by remember(fadeDistancePx) {
                derivedStateOf { stickyHeaderAlpha(listState, "wind_map", fadeDistancePx) }
            }
            val precipMapHeaderAlpha by remember(fadeDistancePx) {
                derivedStateOf { stickyHeaderAlpha(listState, "precip_map", fadeDistancePx) }
            }
            val alertsHeaderAlpha by remember(fadeDistancePx) {
                derivedStateOf { stickyHeaderAlpha(listState, "alerts", fadeDistancePx) }
            }

            // Dynamic top gap for each sticky widget. Shrinks from 32dp to 0
            // as the previous sticky widget gets pushed/shrunk by this one.
            // When the previous sticky is fully consumed, this sticky's card
            // sits flush at the top (gap = 0). When the previous sticky is
            // fully visible (no push), gap = 32dp.
            val dailyGap by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "hourly" } ?: return@derivedStateOf 0.dp
                    val push = (-info.offset).toFloat().coerceAtLeast(0f)
                    val ratio = if (info.size > 0) (push / info.size.toFloat()).coerceIn(0f, 1f) else 0f
                    (16f * (1f - ratio)).dp
                }
            }
            val windGap by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "daily" } ?: return@derivedStateOf 0.dp
                    val push = (-info.offset).toFloat().coerceAtLeast(0f)
                    val ratio = if (info.size > 0) (push / info.size.toFloat()).coerceIn(0f, 1f) else 0f
                    (16f * (1f - ratio)).dp
                }
            }
            val precipMapGap by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "wind_map" } ?: return@derivedStateOf 0.dp
                    val push = (-info.offset).toFloat().coerceAtLeast(0f)
                    val ratio = if (info.size > 0) (push / info.size.toFloat()).coerceIn(0f, 1f) else 0f
                    (16f * (1f - ratio)).dp
                }
            }
            val precipGap by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "precip_map" } ?: return@derivedStateOf 0.dp
                    val push = (-info.offset).toFloat().coerceAtLeast(0f)
                    val ratio = if (info.size > 0) (push / info.size.toFloat()).coerceIn(0f, 1f) else 0f
                    (16f * (1f - ratio)).dp
                }
            }
            val alertsGap by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.key == "precipitation" } ?: return@derivedStateOf 0.dp
                    val push = (-info.offset).toFloat().coerceAtLeast(0f)
                    val ratio = if (info.size > 0) (push / info.size.toFloat()).coerceIn(0f, 1f) else 0f
                    (16f * (1f - ratio)).dp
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
                    Spacer(Modifier.height(16.dp))
                }

                stickyHeader(key = "hourly") {
                    StickyGradientBox(
                        skyColors = skyColors,
                        outerY = outerY,
                        parentHeightPx = parentHeightPx,
                    ) {
                        HourlyForecastCard(
                            hourlyItems = uiState.hourlyItems,
                            headerPushPx = hourlyPushPx,
                            headerAlpha = hourlyHeaderAlpha,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }
                }

                stickyHeader(key = "daily") {
                    Box(modifier = Modifier.padding(top = dailyGap)) {
                        StickyGradientBox(
                            skyColors = skyColors,
                            outerY = outerY,
                            parentHeightPx = parentHeightPx,
                        ) {
                            TenDayForecastCard(
                                dailyForecast = uiState.dailyForecast,
                                headerPushPx = dailyPushPx,
                                headerAlpha = dailyHeaderAlpha,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            )
                        }
                    }
                }

                stickyHeader(key = "wind_map") {
                    Box(modifier = Modifier.padding(top = windGap)) {
                        StickyGradientBox(
                            skyColors = skyColors,
                            outerY = outerY,
                            parentHeightPx = parentHeightPx,
                        ) {
                            WindMapCard(
                                location = location,
                                locationLabel = uiState.locationName
                                    ?: stringResource(R.string.default_location_name),
                                headerPushPx = windPushPx,
                                headerAlpha = windHeaderAlpha,
                                onClick = onOpenWindMap,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                            )
                        }
                    }
                }

                stickyHeader(key = "precip_map") {
                    Box(modifier = Modifier.padding(top = precipMapGap)) {
                        StickyGradientBox(
                            skyColors = skyColors,
                            outerY = outerY,
                            parentHeightPx = parentHeightPx,
                        ) {
                            PrecipitationMapCard(
                                location = location,
                                locationLabel = uiState.locationName
                                    ?: stringResource(R.string.default_location_name),
                                headerPushPx = precipMapPushPx,
                                headerAlpha = precipMapHeaderAlpha,
                                onClick = onOpenPrecipitationMap,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                            )
                        }
                    }
                }

                stickyHeader(key = "precipitation") {
                    Box(modifier = Modifier.padding(top = precipGap)) {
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

                if (uiState.alerts.isNotEmpty()) {
                    stickyHeader(key = "alerts") {
                        Box(modifier = Modifier.padding(top = alertsGap)) {
                            StickyGradientBox(
                                skyColors = skyColors,
                                outerY = outerY,
                                parentHeightPx = parentHeightPx,
                            ) {
                                AlertCard(
                                    alerts = uiState.alerts,
                                    onClick = { selectedAlert = it },
                                    headerPushPx = alertsPushPx,
                                    headerAlpha = alertsHeaderAlpha,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                )
                            }
                        }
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

    val alert = selectedAlert
    if (alert != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { selectedAlert = null },
            sheetState = sheetState,
        ) {
            WeatherAlertCard(
                alert = alert,
                variant = WeatherAlertCardVariant.Detailed,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp),
            )
        }
    }
}

/**
 * Fade-out alpha for a sticky card's header at the handoff to the next sticky.
 * The card's own height varies (10-day is much taller than 24-hour), so we fade
 * over a small fixed distance — the bottom `fadeDistancePx` of push — so the
 * header stays fully visible during normal scrolling and only dissolves at the
 * very end, just as the next header arrives at the top.
 */
private fun stickyHeaderAlpha(
    listState: LazyListState,
    key: Any,
    fadeDistancePx: Float,
): Float {
    val info = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }
        ?: return 1f
    if (info.size <= 0) return 1f
    val push = (-info.offset).toFloat().coerceAtLeast(0f)
    val remaining = (info.size.toFloat() - push).coerceAtLeast(0f)
    return (remaining / fadeDistancePx).coerceIn(0f, 1f)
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

