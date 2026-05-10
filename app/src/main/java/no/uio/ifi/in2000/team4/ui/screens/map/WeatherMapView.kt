package no.uio.ifi.in2000.team4.ui.screens.map

import android.graphics.PointF
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import no.uio.ifi.in2000.team4.BuildConfig
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.toLatLng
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
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

private const val LOCATION_SOURCE_ID = "location-source"
private const val LOCATION_LAYER_ID = "location-layer"
private const val WEATHER_SOURCE_ID = "weather-source"
private const val WEATHER_LAYER_ID = "weather-layer"
private const val ALERTS_SOURCE_ID = "alerts-source"
private const val ALERTS_FILL_LAYER_ID = "alerts-fill"
private const val ALERTS_LINE_LAYER_ID = "alerts-line"

/**
 * Self-contained MapLibre map with weather shader, WMS raster layers,
 * and alert polygons.  Accepts a pure state object and event callbacks
 * — all MapLibre internals (lifecycle, GL thread, style management)
 * are encapsulated here so MapScreen remains a layout composable.
 */
@Composable
fun WeatherMapView(
    uiState: MapUiState,
    onAlertClick: (String) -> Unit,
    onMapTap: (Coordinates) -> Unit,
    onSeekTo: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember { MapView(context) }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var shaderLayerReady by remember { mutableStateOf(false) }

    // ---- Lifecycle ----

    DisposableEffect(lifecycleOwner) {
        mapView.onCreate(null)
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

    // ---- Center camera on selected location ----

    val center = uiState.center
    LaunchedEffect(center, mapLibreMap) {
        mapLibreMap?.animateCamera(
            CameraUpdateFactory.newLatLng(center.toLatLng()),
            300,
        )
        mapLibreMap?.style?.let { style ->
            updateLocationMarker(style, center)
        }
    }

    // ---- Derived state ----

    val activeLayer = uiState.activeLayer
    val currentTimeIndex = uiState.currentTimeIndex
    val alertsGeoJson = uiState.alertsGeoJson
    val showAlerts = uiState.showAlerts
    val wmsLayer = uiState.wmsLayer
    val weatherAnimation = uiState.weatherAnimation

    // ---- Shader textures ----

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
        if (uiState.isPlaying) return@LaunchedEffect
        val frame = anim.frames.getOrNull(currentTimeIndex) ?: return@LaunchedEffect
        val next = anim.frames.getOrNull((currentTimeIndex + 1) % anim.frames.size) ?: frame
        mapView.queueEvent {
            updateShaderTexture(frame.width, frame.height, frame.pixels)
            updateShaderNextTexture(next.width, next.height, next.pixels)
            updateShaderBlendFactor(0f)
        }
        mapLibreMap?.triggerRepaint()
    }

    // ---- Cross-fade animation loop ----

    val isPlaying = uiState.isPlaying
    LaunchedEffect(isPlaying, weatherAnimation, shaderLayerReady) {
        if (!isPlaying || !shaderLayerReady) return@LaunchedEffect
        val anim = weatherAnimation ?: return@LaunchedEffect
        if (anim.frames.size < 2) return@LaunchedEffect

        val intervalMs = ANIMATION_INTERVAL_MS
        var currentIdx = uiState.currentTimeIndex

        while (true) {
            val startTime = withFrameMillis { it }
            var elapsed = 0L

            while (elapsed < intervalMs) {
                withFrameMillis { frameTime ->
                    elapsed = frameTime - startTime
                    val t = (elapsed.toFloat() / intervalMs).coerceIn(0f, 1f)
                    mapView.queueEvent { updateShaderBlendFactor(t) }
                    mapLibreMap?.triggerRepaint()
                }
            }

            val nextIndex = (currentIdx + 1) % anim.frames.size
            val upcomingIndex = (nextIndex + 1) % anim.frames.size
            val upcoming = anim.frames[upcomingIndex]

            mapView.queueEvent {
                swapShaderTextures()
                updateShaderNextTexture(upcoming.width, upcoming.height, upcoming.pixels)
            }
            mapLibreMap?.triggerRepaint()

            onSeekTo(nextIndex)
            currentIdx = nextIndex
        }
    }

    // ---- Layer switching ----

    LaunchedEffect(activeLayer, alertsGeoJson) {
        mapLibreMap?.style?.let { style ->
            when (activeLayer) {
                MapLayer.PRECIPITATION -> {
                    removeWeatherLayer(style)
                    removeAlertsLayer(style)
                }
                MapLayer.TEMPERATURE, MapLayer.WIND -> {
                    replaceWeatherLayer(style, wmsLayer!!, null)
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
    }

    // ---- MapView ----

    AndroidView(
        factory = {
            mapView.apply {
                getMapAsync { map ->
                    mapLibreMap = map

                    map.cameraPosition = CameraPosition.Builder()
                        .target(uiState.center.toLatLng())
                        .zoom(uiState.zoom)
                        .build()

                    map.uiSettings.setLogoMargins(
                        map.uiSettings.logoMarginLeft + 40,
                        map.uiSettings.logoMarginTop,
                        map.uiSettings.logoMarginRight,
                        map.uiSettings.logoMarginBottom + 220,
                    )

                    map.uiSettings.setAttributionMargins(
                        map.uiSettings.attributionMarginLeft + 48,
                        map.uiSettings.attributionMarginTop,
                        map.uiSettings.attributionMarginRight,
                        map.uiSettings.attributionMarginBottom + 222,
                    )

                    map.uiSettings.setCompassMargins(
                        map.uiSettings.compassMarginLeft,
                        map.uiSettings.compassMarginTop + 280,
                        map.uiSettings.compassMarginRight + 26,
                        map.uiSettings.compassMarginBottom,
                    )

                    val styleUrl = "https://static.klrt.no/map/klart_white.json" +
                            "?key=${BuildConfig.PROTOMAPS_API_KEY}"

                    map.setStyle(Style.Builder().fromUri(styleUrl)) { style ->
                        addShaderLayer(style)
                        addLocationMarkerLayer(style, center)
                        shaderLayerReady = true

                        if (wmsLayer != null && activeLayer != MapLayer.PRECIPITATION) {
                            addWeatherLayer(style, wmsLayer, null)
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
                            onAlertClick(alertId)
                        } else {
                            onMapTap(Coordinates(latLng.latitude, latLng.longitude))
                        }

                        true
                    }

                }
            }
        },
        modifier = modifier,
    )
}

// ---- MapLibre style helpers ----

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

private fun locationGeoJson(coords: Coordinates): String =
    FeatureCollection.fromFeature(
        Feature.fromGeometry(Point.fromLngLat(coords.longitude, coords.latitude))
    ).toJson()

private fun addLocationMarkerLayer(style: Style, coords: Coordinates) {
    val source = GeoJsonSource(LOCATION_SOURCE_ID, locationGeoJson(coords))
    style.addSource(source)

    val circle = CircleLayer(LOCATION_LAYER_ID, LOCATION_SOURCE_ID).withProperties(
        PropertyFactory.circleRadius(4f),
        PropertyFactory.circleColor("#2196F3"),
    )
    style.addLayer(circle)
}

private fun updateLocationMarker(style: Style, coords: Coordinates) {
    val source = style.getSourceAs<GeoJsonSource>(LOCATION_SOURCE_ID) ?: return
    source.setGeoJson(locationGeoJson(coords))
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
