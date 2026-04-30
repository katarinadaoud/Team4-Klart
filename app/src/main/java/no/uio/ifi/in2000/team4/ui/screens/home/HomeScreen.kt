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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.components.placesearch.PlaceSearchModal
import no.uio.ifi.in2000.team4.ui.screens.home.components.HourlyForecastCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.PrecipitationCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.TenDayForecastCard
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

private const val WEATHER_HEADER_KEY = "weather_header"

private val LOCATION_SUMMARY_HEIGHT = 72.dp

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

