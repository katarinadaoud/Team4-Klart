package no.uio.ifi.in2000.team4.ui.screens.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCard
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCardVariant
import no.uio.ifi.in2000.team4.ui.screens.map.components.LayerSelector
import no.uio.ifi.in2000.team4.ui.screens.map.components.MapSearchBar
import no.uio.ifi.in2000.team4.ui.screens.map.components.PlaceWeatherCard
import no.uio.ifi.in2000.team4.ui.screens.map.components.TimelineScrubber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    initialLayer: MapLayer? = null,
    viewModel: MapScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialLayer) {
        if (initialLayer != null) {
            viewModel.selectLayer(initialLayer)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        WeatherMapView(
            uiState = uiState,
            onAlertClick = { viewModel.selectAlert(it) },
            onSeekTo = { viewModel.seekTo(it) },
            onMapLongPress = { viewModel.selectPlaceAt(it) },
            modifier = Modifier.fillMaxSize(),
        )

        MapSearchBar(
            query = uiState.searchQuery,
            results = uiState.searchResults,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onPlaceSelected = { viewModel.selectPlace(it) },
            onClear = { viewModel.dismissPlace() },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .fillMaxWidth(0.65f)
                .padding(16.dp),
        )

        LayerSelector(
            activeLayer = uiState.activeLayer,
            onLayerSelected = { viewModel.selectLayer(it) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val selectedPlace = uiState.selectedPlace
            if (selectedPlace != null) {
                PlaceWeatherCard(
                    place = selectedPlace,
                    weather = uiState.placeWeather,
                    alerts = uiState.placeAlerts,
                    onDismiss = { viewModel.dismissPlace() },
                    onAlertClick = { viewModel.selectAlert(it.identifier) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (!uiState.showAlerts) {
                TimelineScrubber(
                    timeLabel = uiState.currentTimeLabel,
                    stepCount = uiState.timeSteps.size,
                    currentIndex = uiState.currentTimeIndex,
                    isPlaying = uiState.isPlaying,
                    onTogglePlayback = { viewModel.togglePlayback() },
                    onSeek = {
                        viewModel.seekTo(it)
                        viewModel.pause()
                    },
                )
            }
        }
    }

    val selectedAlert = uiState.selectedAlert
    if (selectedAlert != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissAlert() },
            sheetState = sheetState,
        ) {
            WeatherAlertCard(
                alert = selectedAlert,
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
