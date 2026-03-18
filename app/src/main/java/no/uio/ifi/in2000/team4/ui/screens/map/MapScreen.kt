package no.uio.ifi.in2000.team4.ui.screens.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.BuildConfig
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet

private const val WEATHER_SOURCE_ID = "weather-source"
private const val WEATHER_LAYER_ID = "weather-layer"

/**
 * Map composable that displays a Protomaps basemap with a switchable WMS weather overlay.
 *
 * @param initialCenter starting coordinates (defaults to Oslo)
 * @param viewModel the [MapScreenViewModel] managing map state
 */
@Composable
fun MapScreen(
    initialCenter: Coordinates = OSLO,
    viewModel: MapScreenViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember { MapView(context) }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }

    // Lifecycle management for MapView
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    val activeLayer = uiState.activeLayer

    // Only update WMS layer when the selection actually changes
    LaunchedEffect(activeLayer) {
        mapLibreMap?.style?.let { style ->
            replaceWeatherLayer(style, activeLayer)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = {
                mapView.apply {
                    getMapAsync { map ->
                        mapLibreMap = map

                        map.cameraPosition = CameraPosition.Builder()
                            .target(LatLng(initialCenter.latitude, initialCenter.longitude))
                            .zoom(uiState.zoom)
                            .build()

                        val styleUrl = "https://api.protomaps.com/styles/v5/light/en.json" +
                                "?key=${BuildConfig.PROTOMAPS_API_KEY}"

                        map.setStyle(Style.Builder().fromUri(styleUrl)) { style ->
                            addWeatherLayer(style, activeLayer)
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        LayerSelector(
            activeLayer = activeLayer,
            onLayerSelected = { viewModel.selectLayer(it) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )
    }
}

@Composable
private fun LayerSelector(
    activeLayer: WmsLayer,
    onLayerSelected: (WmsLayer) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        FilledTonalButton(onClick = { expanded = true }) {
            Text(activeLayer.displayName)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            WmsLayer.entries.forEach { layer ->
                DropdownMenuItem(
                    text = { Text(layer.displayName) },
                    onClick = {
                        onLayerSelected(layer)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun addWeatherLayer(style: Style, layer: WmsLayer) {
    val source = RasterSource(
        WEATHER_SOURCE_ID,
        TileSet("2.1.0", layer.buildUrlTemplate()),
        256
    )
    style.addSource(source)
    style.addLayer(RasterLayer(WEATHER_LAYER_ID, WEATHER_SOURCE_ID))
}

private fun replaceWeatherLayer(style: Style, layer: WmsLayer) {
    style.removeLayer(WEATHER_LAYER_ID)
    style.removeSource(WEATHER_SOURCE_ID)
    addWeatherLayer(style, layer)
}
