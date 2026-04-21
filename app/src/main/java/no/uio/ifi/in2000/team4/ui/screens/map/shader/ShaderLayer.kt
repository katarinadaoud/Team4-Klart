package no.uio.ifi.in2000.team4.ui.screens.map.shader

import android.util.Log
import no.uio.ifi.in2000.team4.data.weather.datasource.LngLat
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CustomLayer

/**
 * High-level entry point for the weather shader layer.
 *
 * Everything above this file — datasources, ViewModel, Compose state — speaks
 * WGS84 lng/lat.  MapLibre's projection matrix, however, expects vertex
 * positions in Mercator [0,1] tile-space (see vertex shader in
 * `weather_shader_layer.cpp`).  So this file is the one and only place where
 * the WGS84 → Mercator projection happens; everything downstream (JNI, the
 * C++ host, the GL shaders) is already in Mercator.
 *
 * Not a class because there is exactly one weather layer in the app and the
 * functions are called from a few specific sites only — a top-level API is
 * simpler than an instance with no collaborators.
 */
private const val TAG = "ShaderLayer"

private var bridge: WeatherShaderBridge? = null

fun addShaderLayer(style: Style) {
    val b = WeatherShaderBridge()
    bridge = b
    val host = b.nativeCreateContext()
    val layer = CustomLayer(WeatherShaderBridge.LAYER_ID, host)
    style.addLayer(layer)
}

fun removeShaderLayer(style: Style) {
    style.removeLayer(WeatherShaderBridge.LAYER_ID)
    bridge = null
}

/**
 * Update the shader quad using 4 independent geographic corners.
 *
 * Each corner is projected to Mercator [0,1] independently, so the 4 points
 * do not have to form an axis-aligned rectangle — useful in case we ever
 * add a PNG source rendered in a non-Mercator projection.  For the current
 * EPSG:3857 klrt.no source the 4 corners collapse to a rectangle and the
 * free-form signature is unused capability.
 *
 * Skips silently if [addShaderLayer] hasn't run yet — that race can happen
 * on cold start when the texture arrives before MapLibre finishes loading
 * the style.  [MapScreen] gates the upload on a `shaderLayerReady` flag to
 * retry once the layer is attached, so losing a single call is fine.
 */
fun updateShaderBounds(sw: LngLat, se: LngLat, ne: LngLat, nw: LngLat) {
    val b = bridge ?: run {
        Log.w(TAG, "updateShaderBounds called before addShaderLayer — skipping")
        return
    }

    val mSw = MercatorCoordinate.fromLngLat(sw.lng, sw.lat)
    val mSe = MercatorCoordinate.fromLngLat(se.lng, se.lat)
    val mNe = MercatorCoordinate.fromLngLat(ne.lng, ne.lat)
    val mNw = MercatorCoordinate.fromLngLat(nw.lng, nw.lat)

    Log.i(TAG, "updateShaderBounds lngLat: SW=$sw SE=$se NE=$ne NW=$nw")
    Log.i(
        TAG,
        "updateShaderBounds mercator: " +
            "SW=(${mSw.x}, ${mSw.y}) SE=(${mSe.x}, ${mSe.y}) " +
            "NE=(${mNe.x}, ${mNe.y}) NW=(${mNw.x}, ${mNw.y})"
    )

    b.nativeSetBounds(
        mSw.x.toFloat(), mSw.y.toFloat(),
        mSe.x.toFloat(), mSe.y.toFloat(),
        mNe.x.toFloat(), mNe.y.toFloat(),
        mNw.x.toFloat(), mNw.y.toFloat(),
    )
}

fun updateShaderTexture(width: Int, height: Int, greyscalePixels: ByteArray) {
    bridge?.nativeSetTexture(width, height, greyscalePixels)
}

fun updateShaderNextTexture(width: Int, height: Int, greyscalePixels: ByteArray) {
    bridge?.nativeSetNextTexture(width, height, greyscalePixels)
}

fun setShaderVisible(visible: Boolean) {
    bridge?.nativeSetVisible(visible)
}

fun updateShaderBlendFactor(t: Float) {
    bridge?.nativeSetBlendFactor(t)
}

fun swapShaderTextures() {
    bridge?.nativeSwapTextures()
}
