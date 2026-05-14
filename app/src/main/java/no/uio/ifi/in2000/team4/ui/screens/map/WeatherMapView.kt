package no.uio.ifi.in2000.team4.ui.screens.map

import android.graphics.PointF
import android.view.ViewGroup
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.delay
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
import org.maplibre.android.maps.AttributionDialogManager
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
    val activity = LocalActivity.current!!
    val isDark = AppTheme.isDark

    val holder = remember(activity) {
        EntryPointAccessors
            .fromActivity(activity, MapViewHolderEntryPoint::class.java)
            .mapViewHolder()
    }
    val mapView = holder.mapView
    val mapLibreMap = holder.mapLibreMap
    val shaderLayerReady = holder.isStyleInitialized


    val entryKey = remember { Any() }
    val currentOnAlertClick by rememberUpdatedState(onAlertClick)
    val currentOnMapTap by rememberUpdatedState(onMapTap)

    LaunchedEffect(activity, mapLibreMap) {
        val map = mapLibreMap ?: return@LaunchedEffect
        map.uiSettings.setAttributionDialogManager(AttributionDialogManager(activity, map))
    }

    LifecycleResumeEffect(mapView) {
        mapView.onStart()
        mapView.onResume()

        onPauseOrDispose {
            mapView.onPause()
            mapView.onStop()
        }
    }

    // ---- Center camera on selected location ----

    val center = uiState.center
    LaunchedEffect(center, mapLibreMap) {
        mapLibreMap?.animateCamera(
            CameraUpdateFactory.newLatLng(center.toLatLng()),
            300,
        )
    }

    // ---- Load / reload base style when theme switches ----
    LaunchedEffect(isDark, mapLibreMap) {
        val map = mapLibreMap ?: return@LaunchedEffect
        holder.isStyleInitialized = false

        val styleName = if (isDark) "klart_dark" else "klart_light"
        val styleUrl = "https://static.klrt.no/map/$styleName.json" +
                "?key=${BuildConfig.PROTOMAPS_API_KEY}"

        map.setStyle(Style.Builder().fromUri(styleUrl)) { style ->
            addShaderLayer(style)
            addLocationMarkerLayer(style, center)
            holder.isStyleInitialized = true
        }
    }


    val scrubberVisible = !uiState.showAlerts && uiState.timeSteps.size >= 2

    LaunchedEffect(scrubberVisible, mapLibreMap) {
        val map = mapLibreMap ?: return@LaunchedEffect

        val lift = if (scrubberVisible) 250 else 40
        val left = if (scrubberVisible) 50 else 40

        map.uiSettings.setLogoMargins(
            left,
            map.uiSettings.logoMarginTop,
            map.uiSettings.logoMarginRight,
            lift,
        )

        map.uiSettings.setAttributionMargins(
            left + 240,
            map.uiSettings.attributionMarginTop,
            map.uiSettings.attributionMarginRight,
            lift + 2,
        )
    }

    val markerCoords = uiState.tapCoordinates ?: center
    LaunchedEffect(markerCoords, mapLibreMap) {
        mapLibreMap?.style?.let { style ->
            updateLocationMarker(style, markerCoords)
        }
    }

    val tapCoordinates = uiState.tapCoordinates
    LaunchedEffect(tapCoordinates, mapLibreMap) {
        if (tapCoordinates != null) {
            val map = mapLibreMap ?: return@LaunchedEffect
            val target = CameraPosition.Builder()
                .target(tapCoordinates.toLatLng())
                .zoom(11.0)
                .padding(0.0, 0.0, 0.0, 1100.0)
                .build()

            map.animateCamera(CameraUpdateFactory.newCameraPosition(target), 300)
        }
    }

    // ---- Derived state ----

    val activeLayer = uiState.activeLayer
    val currentTimeIndex = uiState.currentTimeIndex
    val alertsGeoJson = uiState.alertsGeoJson
    val wmsLayer = uiState.wmsLayer
    val weatherAnimation = uiState.weatherAnimation

    // ---- Shader textures ----

    LaunchedEffect(weatherAnimation, shaderLayerReady, entryKey) {
        if (!shaderLayerReady) return@LaunchedEffect

        if (weatherAnimation == null) {
            mapView.queueEvent { setShaderVisible(false) }
            mapLibreMap?.triggerRepaint()
            return@LaunchedEffect
        }

        val first = weatherAnimation.frames.getOrNull(0) ?: return@LaunchedEffect
        val second = weatherAnimation.frames.getOrNull(1) ?: first

        mapView.queueEvent {
            setShaderVisible(true)
            updateShaderBounds(
                weatherAnimation.sw, weatherAnimation.se,
                weatherAnimation.ne, weatherAnimation.nw)
            updateShaderTexture(first.width, first.height, first.pixels)
            updateShaderNextTexture(second.width, second.height, second.pixels)
            updateShaderBlendFactor(0f)
        }
        mapLibreMap?.triggerRepaint()
    }

    // Hard-swap on manual seek (no cross-fade, instant jump).
    LaunchedEffect(currentTimeIndex, weatherAnimation, shaderLayerReady, entryKey) {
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
    LaunchedEffect(isPlaying, weatherAnimation, shaderLayerReady, entryKey) {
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

    val currentTime = uiState.timeSteps.getOrNull(currentTimeIndex)
    LaunchedEffect(activeLayer, alertsGeoJson, currentTime, shaderLayerReady) {
        if (!shaderLayerReady) return@LaunchedEffect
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
                MapLayer.ALERTS -> {
                    removeWeatherLayer(style)
                    if (alertsGeoJson != null) {
                        updateAlertsLayer(style, alertsGeoJson)
                    }
                }
            }
        }
    }

    LaunchedEffect(isPlaying, activeLayer, uiState.timeSteps.size, entryKey) {
        if (!isPlaying) return@LaunchedEffect
        if (activeLayer != MapLayer.TEMPERATURE && activeLayer != MapLayer.WIND) {
            return@LaunchedEffect
        }
        val stepCount = uiState.timeSteps.size
        if (stepCount < 2) return@LaunchedEffect

        var idx = uiState.currentTimeIndex
        while (true) {
            delay(ANIMATION_INTERVAL_MS)
            idx = (idx + 1) % stepCount
            onSeekTo(idx)
        }
    }

    // ---- MapView ----

    AndroidView(
        factory = {
            // The held MapView may still be attached to the previous composition's
            // wrapper FrameLayout; detach before re-parenting.
            (mapView.parent as? ViewGroup)?.removeView(mapView)

            mapView.getMapAsync { map ->
                // A previous composition may have already finished initialization
                // (its callback fired into the holder). The held map and style are
                // still valid — just bail.
                if (holder.mapLibreMap != null) return@getMapAsync

                holder.mapLibreMap = map
                map.uiSettings.setAttributionDialogManager(AttributionDialogManager(activity, map))

                map.cameraPosition = CameraPosition.Builder()
                    .target(uiState.center.toLatLng())
                    .zoom(uiState.zoom)
                    .build()

                map.uiSettings.setLogoMargins(
                    map.uiSettings.logoMarginLeft + 20,
                    map.uiSettings.logoMarginTop,
                    map.uiSettings.logoMarginRight,
                    map.uiSettings.logoMarginBottom,
                )

                map.uiSettings.setAttributionMargins(
                    map.uiSettings.attributionMarginLeft + 28,
                    map.uiSettings.attributionMarginTop,
                    map.uiSettings.attributionMarginRight,
                    map.uiSettings.attributionMarginBottom,
                )

                map.uiSettings.setCompassMargins(
                    map.uiSettings.compassMarginLeft,
                    map.uiSettings.compassMarginTop + 280,
                    map.uiSettings.compassMarginRight + 26,
                    map.uiSettings.compassMarginBottom,
                )

                map.addOnMapClickListener { latLng ->
                    val screenPoint = map.projection.toScreenLocation(latLng)
                    val features = map.queryRenderedFeatures(
                        PointF(screenPoint.x, screenPoint.y),
                        ALERTS_FILL_LAYER_ID,
                    )
                    val alertId = features.firstOrNull()?.getStringProperty("alertId")
                    if (alertId != null) currentOnAlertClick(alertId)
                    else currentOnMapTap(Coordinates(latLng.latitude, latLng.longitude))
                    true
                }
            }

            mapView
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
        PropertyFactory.circleRadius(7f),
        PropertyFactory.circleColor("#1873E4"),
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
