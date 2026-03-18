package no.uio.ifi.in2000.team4.ui.screens.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet

/**
 * A vanilla MapScreen displaying Protomaps with a WMS overlay.
 *
 * Usage:
 *  In dumb mode, just call MapScreen()
 *  For a modified location, call MapScreen(target = LatLng(lat, lon))
 *  For a modified zoom, call MapScreen(zoom = zoom)
 *  For a modified WMS URL, call MapScreen(wmsUrl = url)
 */
@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    target: LatLng = LatLng(39.8, -98.5), // Centered on US
    zoom: Double = 2.0,
    wmsUrl: String = "https://mesonet.agron.iastate.edu/cgi-bin/wms/nexrad/n0r.cgi?" +
            "service=WMS&request=GetMap&layers=nexrad-n0r-900913&format=image/png&transparent=true" +
            "&version=1.1.1&height=256&width=256&srs=EPSG:3857&bbox={bbox-epsg-3857}"
) {
    val context = LocalContext.current

    val mapView = remember { MapView(context) }

    AndroidView(
        factory = {
            mapView.apply {
                getMapAsync { map ->
                    // Set camera to target
                    map.cameraPosition = CameraPosition.Builder()
                        .target(target)
                        .zoom(zoom)
                        .build()

                    // Apply Style and add WMS
                    map.setStyle(
                        Style.Builder().fromUri("https://api.protomaps.com/styles/v5/light/en.json?key=2ce7ad180e409882")
                    ) { style ->
                        addWeatherLayer(style, wmsUrl)
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    )
}

private fun addWeatherLayer(style: Style, url: String) {
    val sourceId = "weather-source"
    val layerId = "weather-layer"

    val webSource = RasterSource(
        sourceId,
        TileSet("2.1.0", url),
        256
    )

    style.addSource(webSource)
    style.addLayer(RasterLayer(layerId, sourceId))
}