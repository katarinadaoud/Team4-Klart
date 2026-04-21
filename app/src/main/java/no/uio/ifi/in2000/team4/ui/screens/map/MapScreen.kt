package no.uio.ifi.in2000.team4.ui.screens.map

import android.graphics.PointF
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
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
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCard
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCardVariant
import no.uio.ifi.in2000.team4.ui.screens.map.components.LayerSelector
import no.uio.ifi.in2000.team4.ui.screens.map.components.MapSearchBar
import no.uio.ifi.in2000.team4.ui.screens.map.components.PlaceWeatherCard
import no.uio.ifi.in2000.team4.ui.screens.map.components.TimelineScrubber
import no.uio.ifi.in2000.team4.ui.screens.map.shader.addShaderLayer
import no.uio.ifi.in2000.team4.ui.screens.map.shader.setShaderVisible
import no.uio.ifi.in2000.team4.ui.screens.map.shader.swapShaderTextures
import no.uio.ifi.in2000.team4.ui.screens.map.shader.updateShaderBlendFactor
import no.uio.ifi.in2000.team4.ui.screens.map.shader.updateShaderBounds
import no.uio.ifi.in2000.team4.ui.screens.map.shader.updateShaderNextTexture
import no.uio.ifi.in2000.team4.ui.screens.map.shader.updateShaderTexture
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet

private const val WEATHER_SOURCE_ID = "weather-source"
private const val WEATHER_LAYER_ID = "weather-layer"
private const val ALERTS_SOURCE_ID = "alerts-source"
private const val ALERTS_FILL_LAYER_ID = "alerts-fill"
private const val ALERTS_LINE_LAYER_ID = "alerts-line"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    viewModel: MapScreenViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember { MapView(context) }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }

    // Two async paths need to converge before the shader upload can run:
    // the MapLibre style finishing loading (so we can addShaderLayer) and
    // the ViewModel emitting a decoded WeatherAnimation.  Whichever finishes
    // second wins the race.  This flag lets the texture LaunchedEffect
    // below key on both events so it re-fires when the layer is attached.
    var shaderLayerReady by remember { mutableStateOf(false) }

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
    val currentTime = uiState.currentTime
    val currentTimeIndex = uiState.currentTimeIndex
    val alertsGeoJson = uiState.alertsGeoJson
    val showAlerts = uiState.showAlerts
    val wmsLayer = uiState.wmsLayer
    val selectedPlace = uiState.selectedPlace
    val weatherAnimation = uiState.weatherAnimation

    // Animate camera to selected place
    LaunchedEffect(selectedPlace) {
        val place = selectedPlace ?: return@LaunchedEffect
        mapLibreMap?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(place.coordinates, 8.0),
            1000
        )
    }

    // Set shader bounds and upload initial textures when animation data arrives.
    // When animation is null (temperature, wind, farevarsler), hide the shader
    // so it doesn't cover the base map or WMS RasterLayer.
    LaunchedEffect(weatherAnimation, shaderLayerReady) {
        if (!shaderLayerReady) return@LaunchedEffect
        val anim = weatherAnimation
        if (anim == null) {
            mapView.queueEvent { setShaderVisible(false) }
            mapLibreMap?.triggerRepaint()
            return@LaunchedEffect
        }
        val first = anim.frames.getOrNull(0) ?: return@LaunchedEffect
        val second = anim.frames.getOrNull(1) ?: first
        mapView.queueEvent {
            setShaderVisible(true)
            updateShaderBounds(anim.sw, anim.se, anim.ne, anim.nw)
            updateShaderTexture(first.width, first.height, first.pixels)
            updateShaderNextTexture(second.width, second.height, second.pixels)
            updateShaderBlendFactor(0f)
        }
        mapLibreMap?.triggerRepaint()
    }

    // Hard-swap on manual seek (no cross-fade, instant jump).
    LaunchedEffect(currentTimeIndex, weatherAnimation, shaderLayerReady) {
        if (!shaderLayerReady) return@LaunchedEffect
        val anim = weatherAnimation ?: return@LaunchedEffect
        if (uiState.isPlaying) return@LaunchedEffect  // play loop handles its own uploads
        val frame = anim.frames.getOrNull(currentTimeIndex) ?: return@LaunchedEffect
        val next = anim.frames.getOrNull((currentTimeIndex + 1) % anim.frames.size) ?: frame
        mapView.queueEvent {
            updateShaderTexture(frame.width, frame.height, frame.pixels)
            updateShaderNextTexture(next.width, next.height, next.pixels)
            updateShaderBlendFactor(0f)
        }
        mapLibreMap?.triggerRepaint()
    }

    // Cross-fade animation loop: when playing, smoothly blend u_t from 0→1
    // over ANIMATION_INTERVAL_MS, then swap textures, advance index, load
    // the next frame, and repeat.
    val isPlaying = uiState.isPlaying
    LaunchedEffect(isPlaying, weatherAnimation, shaderLayerReady) {
        if (!isPlaying || !shaderLayerReady) return@LaunchedEffect
        val anim = weatherAnimation ?: return@LaunchedEffect
        if (anim.frames.size < 2) return@LaunchedEffect

        val intervalMs = ANIMATION_INTERVAL_MS
        val stepMs = 16L  // ~60 fps blend updates

        while (true) {
            val startTime = withFrameMillis { it }
            var elapsed = 0L

            // Animate u_t from 0 → 1
            while (elapsed < intervalMs) {
                withFrameMillis { frameTime ->
                    elapsed = frameTime - startTime
                    val t = (elapsed.toFloat() / intervalMs).coerceIn(0f, 1f)
                    mapView.queueEvent { updateShaderBlendFactor(t) }
                    mapLibreMap?.triggerRepaint()
                }
            }

            // Advance to next frame: swap textures and load the upcoming frame
            val state = viewModel.uiState.value
            val nextIndex = (state.currentTimeIndex + 1) % anim.frames.size
            val upcomingIndex = (nextIndex + 1) % anim.frames.size
            val upcoming = anim.frames[upcomingIndex]

            mapView.queueEvent {
                swapShaderTextures()
                updateShaderNextTexture(upcoming.width, upcoming.height, upcoming.pixels)
            }
            mapLibreMap?.triggerRepaint()

            viewModel.seekTo(nextIndex)
        }
    }

    // Update layers when selection or time changes.
    // Precipitation: shader handles rendering — no WMS raster needed.
    // Temperature/Wind: MapLibre RasterLayer with Victoria WMS tiles.
    // Farevarsler: alert polygons only, no weather overlay.
    //
    // Debounce: switching layers changes both activeLayer and currentTime
    // in quick succession; without the delay the first replaceWeatherLayer
    // call's tiles get cancelled by the second call before they load.
    LaunchedEffect(activeLayer, currentTime, alertsGeoJson) {
        kotlinx.coroutines.delay(150)
        mapLibreMap?.style?.let { style ->
            when (activeLayer) {
                MapLayer.PRECIPITATION -> {
                    removeWeatherLayer(style)
                    removeAlertsLayer(style)
                }
                MapLayer.TEMPERATURE, MapLayer.WIND -> {
                    replaceWeatherLayer(style, wmsLayer!!, currentTime)
                    removeAlertsLayer(style)
                }
                MapLayer.FAREVARSLER -> {
                    removeWeatherLayer(style)
                    if (alertsGeoJson != null) {
                        updateAlertsLayer(style, alertsGeoJson)
                    }
                }
            }
        }
        // Re-center on selected place after layer switch
        if (selectedPlace != null) {
            mapLibreMap?.animateCamera(
                CameraUpdateFactory.newLatLngZoom(selectedPlace.coordinates, 8.0),
                500
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                MapView(
                    context,
                    MapLibreMapOptions.createFromAttributes(context).textureMode(true)
                ).apply {
                    post {
                        getMapAsync { map ->
                            mapLibreMap = map

                            map.cameraPosition = CameraPosition.Builder()
                                .target(uiState.center)
                                .zoom(uiState.zoom)
                                .build()

                            val styleUrl = "https://api.protomaps.com/styles/v5/light/en.json" +
                                    "?key=${BuildConfig.PROTOMAPS_API_KEY}"

                            map.setStyle(Style.Builder().fromUri(styleUrl)) { style ->
                                addShaderLayer(style)
                                shaderLayerReady = true

                                if (wmsLayer != null && activeLayer != MapLayer.PRECIPITATION) {
                                    addWeatherLayer(style, wmsLayer, currentTime)
                                } else if (alertsGeoJson != null && showAlerts) {
                                    updateAlertsLayer(style, alertsGeoJson)
                                }
                            }

                            map.addOnMapClickListener { latLng ->
                                val screenPoint = map.projection.toScreenLocation(latLng)
                                val features = map.queryRenderedFeatures(
                                    PointF(screenPoint.x, screenPoint.y),
                                    ALERTS_FILL_LAYER_ID,
                                )
                                val alertId = features.firstOrNull()
                                    ?.getStringProperty("alertId")

                                if (alertId != null) {
                                    viewModel.selectAlert(alertId)
                                }

                                alertId != null
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        MapSearchBar(
            query = uiState.searchQuery,
            results = uiState.searchResults,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onPlaceSelected = { viewModel.selectPlace(it) },
            onClear = { viewModel.dismissPlace() },
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth(0.65f)
                .padding(16.dp),
        )

        LayerSelector(
            activeLayer = activeLayer,
            onLayerSelected = { viewModel.selectLayer(it) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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

            if (!showAlerts) {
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

private fun addWeatherLayer(style: Style, layer: WmsLayer, time: String?) {
    val source = RasterSource(
        WEATHER_SOURCE_ID,
        TileSet("2.1.0", layer.buildUrlTemplate(time)),
        512
    )
    style.addSource(source)

    val rasterLayer = RasterLayer(WEATHER_LAYER_ID, WEATHER_SOURCE_ID).withProperties(
        PropertyFactory.rasterOpacity(0.5f),
        PropertyFactory.rasterResampling(Property.RASTER_RESAMPLING_LINEAR),
    )
    style.addLayer(rasterLayer)
}

private fun removeWeatherLayer(style: Style) {
    style.removeLayer(WEATHER_LAYER_ID)
    style.removeSource(WEATHER_SOURCE_ID)
}

private fun replaceWeatherLayer(style: Style, layer: WmsLayer, time: String?) {
    removeWeatherLayer(style)
    addWeatherLayer(style, layer, time)
}

private fun removeAlertsLayer(style: Style) {
    style.removeLayer(ALERTS_LINE_LAYER_ID)
    style.removeLayer(ALERTS_FILL_LAYER_ID)
    style.removeSource(ALERTS_SOURCE_ID)
}

private fun updateAlertsLayer(style: Style, geoJson: String) {
    removeAlertsLayer(style)

    val source = GeoJsonSource(ALERTS_SOURCE_ID, geoJson)
    style.addSource(source)

    val fillLayer = FillLayer(ALERTS_FILL_LAYER_ID, ALERTS_SOURCE_ID).withProperties(
        PropertyFactory.fillColor(Expression.get("color")),
        PropertyFactory.fillOpacity(0.3f),
    )
    style.addLayer(fillLayer)

    val lineLayer = LineLayer(ALERTS_LINE_LAYER_ID, ALERTS_SOURCE_ID).withProperties(
        PropertyFactory.lineColor(Expression.get("color")),
        PropertyFactory.lineWidth(2f),
        PropertyFactory.lineOpacity(0.8f),
    )
    style.addLayer(lineLayer)
}
