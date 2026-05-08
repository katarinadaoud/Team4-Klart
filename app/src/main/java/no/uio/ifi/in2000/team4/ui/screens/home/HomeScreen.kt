package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.components.placesearch.PlaceSearchModal
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCard
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCardVariant
import no.uio.ifi.in2000.team4.ui.screens.home.components.AlertCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.CitySelector
import no.uio.ifi.in2000.team4.ui.screens.home.components.CurrentWeatherHeader
import no.uio.ifi.in2000.team4.ui.screens.home.components.HourlyForecastCard
import no.uio.ifi.in2000.team4.ui.screens.home.components.TenDayForecastCard
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.widgets.WidgetFrame

private val LOCATION_SUMMARY_HEIGHT = 72.dp

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenWindMap: () -> Unit = {},
    onOpenPrecipitationMap: () -> Unit = {},
    viewModel: HomeScreenViewModel = hiltViewModel()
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


    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = AppTheme.weather.skyGradient))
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
                        .firstOrNull { it.key == "fixed" }
                    if (headerItem == null) {
                        if (listState.firstVisibleItemIndex > 1) 1f else 0f
                    } else {
                        (-headerItem.offset.toFloat() / headerItem.size.toFloat()).coerceIn(
                            0f,
                            1f
                        ) * 0.75f
                    }
                }
            }
            val locationSummaryAlpha by remember {
                derivedStateOf { (heroFadeProgress * 2f).coerceIn(0f, 1f) }
            }
            val topPadding by remember {
                derivedStateOf { LOCATION_SUMMARY_HEIGHT * locationSummaryAlpha }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(
                    top = topPadding,
                    bottom = 24.dp,
                    start = 14.dp,
                    end = 14.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "fixed") {
                    Box(
                        modifier = Modifier
                            .alpha(1f - heroFadeProgress)
                            .padding(top = 16.dp)
                    ) {
                        CitySelector(
                            cityName = uiState.locationName
                                ?: stringResource(R.string.default_location_name),
                            onClick = { placeSearchActive = true }
                        )
                    }

                    Box(modifier = Modifier.alpha(1f - heroFadeProgress)) {
                        CurrentWeatherHeader(
                            temperature = uiState.currentTemp,
                            weatherSymbol = uiState.weatherSymbol,
                            highTemp = uiState.highTemp,
                            lowTemp = uiState.lowTemp
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(8.dp))
                }

                item(key = "hourly") {
                    WidgetFrame {
                        HourlyForecastCard(
                            hourlyItems = uiState.hourlyItems,
                        )
                    }
                }

                item(key = "daily") {
                    WidgetFrame {
                        TenDayForecastCard(
                            dailyForecast = uiState.dailyForecast,
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(400.dp))
                }

//                item(key = "wind_map") {
//                    WindMapCard(
//                        location = location,
//                        locationLabel = uiState.locationName
//                            ?: stringResource(R.string.default_location_name),
//                        headerPushPx = 0f,
//                        headerAlpha = 1f,
//                        onClick = onOpenWindMap,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(horizontal = 20.dp),
//                    )
//                }
//
//                item(key = "precip_map") {
//                    PrecipitationMapCard(
//                        location = location,
//                        locationLabel = uiState.locationName
//                            ?: stringResource(R.string.default_location_name),
//                        headerPushPx = 0f,
//                        headerAlpha = 1f,
//                        onClick = onOpenPrecipitationMap,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(horizontal = 20.dp),
//                    )
//
//                }
//
//                item(key = "precipitation") {
//                    PrecipitationCard(
//                        precipitation = uiState.precipitationNowcast,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(horizontal = 20.dp)
//                    )
//                }

                if (uiState.alerts.isNotEmpty()) {
                    item(key = "alerts") {
                        AlertCard(
                            alerts = uiState.alerts,
                            onClick = { selectedAlert = it },
                            headerPushPx = 0f,
                            headerAlpha = 1f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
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
                skyColors = AppTheme.weather.skyGradient,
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
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = cityName,
                style = MaterialTheme.typography.titleLarge,
                color = AppTheme.weather.onCard
            )


            Text(
                text = summary,
                style = MaterialTheme.typography.bodyLarge,
                color = AppTheme.weather.onCard
            )
        }
    }
}


