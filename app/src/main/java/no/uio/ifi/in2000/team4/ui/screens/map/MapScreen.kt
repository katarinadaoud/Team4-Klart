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
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCard
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCardVariant
import no.uio.ifi.in2000.team4.ui.screens.map.components.LayerSelector
import no.uio.ifi.in2000.team4.ui.screens.map.components.LocationDetailDrawer
import no.uio.ifi.in2000.team4.ui.screens.map.components.TimelineScrubber
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    initialLayer: MapLayer? = null,
    viewModel: MapScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val window = LocalActivity.current!!.window
    DisposableEffect(Unit) {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        val wasLight = controller.isAppearanceLightStatusBars

        controller.isAppearanceLightStatusBars = true
        onDispose { controller.isAppearanceLightStatusBars = wasLight }
    }

    LaunchedEffect(initialLayer) {
        if (initialLayer != null) {
            viewModel.selectLayer(initialLayer)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        WeatherMapView(
            uiState = uiState,
            onAlertClick = { viewModel.selectAlert(it) },
            onMapTap = { viewModel.onMapTap(it) },
            onSeekTo = { viewModel.seekTo(it) },
            modifier = Modifier.fillMaxSize(),
        )

        LayerSelector(
            activeLayer = uiState.activeLayer,
            onLayerSelected = { viewModel.selectLayer(it) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 10.dp, end = 16.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 8.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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
            containerColor = AppTheme.weather.onCardBackground,
            dragHandle = {
                BottomSheetDefaults.DragHandle(color = AppTheme.weather.onCardMuted)
            },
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

    val tapCoordinates = uiState.tapCoordinates
    if (tapCoordinates != null) {
        LocationDetailDrawer(
            detailState = uiState.tapDetail,
            onDismiss = { viewModel.dismissTap() },
        )
    }
}
