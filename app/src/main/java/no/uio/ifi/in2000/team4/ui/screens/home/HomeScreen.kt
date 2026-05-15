package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Location
import no.uio.ifi.in2000.team4.ui.screens.home.components.CurrentWeatherHeader
import no.uio.ifi.in2000.team4.ui.components.placesearch.PlaceSearchModal
import no.uio.ifi.in2000.team4.ui.screens.home.components.CitySelector
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.theme.LocalHazeState
import no.uio.ifi.in2000.team4.ui.widgets.LocalWidgetNavigation
import no.uio.ifi.in2000.team4.ui.widgets.Widget
import no.uio.ifi.in2000.team4.ui.widgets.WidgetNavigation

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenWindMap: () -> Unit = {},
    onOpenPrecipitationMap: () -> Unit = {},
    viewModel: HomeScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var placeSearchActive by remember { mutableStateOf(false) }
    val hazeState = rememberHazeState()

    if (placeSearchActive) {
        CompositionLocalProvider(LocalHazeState provides hazeState) {
            PlaceSearchModal(
                onDismissRequest = { placeSearchActive = false },
                onPlaceSelect = { place ->
                    viewModel.setLocation(
                        Location(
                            name = place.city ?: place.district ?: place.locality ?: place.name ?: "",
                            coordinates = place.coordinates,
                            timeZone = "",
                        )
                    )
                    placeSearchActive = false
                }
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = AppTheme.weather.skyGradient))
            .hazeSource(hazeState)
    ) {
        val listState = rememberLazyListState()

        val widgetNavigation = remember(onOpenWindMap, onOpenPrecipitationMap) {
            WidgetNavigation(
                openWindMap = onOpenWindMap,
                openPrecipitationMap = onOpenPrecipitationMap,
            )
        }

        CompositionLocalProvider(LocalWidgetNavigation provides widgetNavigation) {
            val itemModifier = Modifier.padding(horizontal = 14.dp)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                stickyHeader(key = "city-selector") {
                    val skyTop = AppTheme.weather.skyGradient.first()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    0f to skyTop,
                                    0.6f to skyTop.copy(alpha = 0.85f),
                                    1f to skyTop.copy(alpha = 0f),
                                )
                            )
                            .statusBarsPadding()
                            .padding(top = 16.dp, bottom = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CitySelector(
                            cityName = uiState.locationName
                                ?: stringResource(R.string.default_location_name),
                            onClick = { placeSearchActive = true }
                        )
                    }
                }

                item(key = "current-weather") {
                    CurrentWeatherHeader(key = "home-current-weather", modifier = itemModifier)
                }

                item(key = "spacer") {
                    Spacer(Modifier.height(16.dp))
                }

                item(key = "transient") {
                    Widget.ALERTS.content(itemModifier, "home-alerts")
                    Widget.PRECIPITATION_NOWCAST.content(itemModifier, "home-precip-nowcast")
                }

                item(key = "hourly") {
                    Widget.HOURLY_FORECAST.content(itemModifier, "home-hourly")
                }

                item(key = "daily") {
                    Widget.TEN_DAY_FORECAST.content(itemModifier, "home-daily")
                }

                item(key = "widget-row") {
                    Row(
                        modifier = itemModifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Widget.UV.content(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            "home-uv",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    }
                }
            }
        }
    }
}
