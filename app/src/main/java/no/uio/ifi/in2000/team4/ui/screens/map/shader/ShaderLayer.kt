package no.uio.ifi.in2000.team4.ui.screens.map.shader

import android.util.Log
import no.uio.ifi.in2000.team4.data.weather.datasource.LngLat
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CustomLayer

private const val TAG = "ShaderLayer"

private var bridge: ExampleCustomLayer? = null

fun addShaderLayer(style: Style) {
    val b = ExampleCustomLayer()
    bridge = b
    val host = b.nativeCreateContext()
    val layer = CustomLayer(ShaderLayerConfig.LAYER_ID, host)
    style.addLayer(layer)
}

fun removeShaderLayer(style: Style) {
    style.removeLayer(ShaderLayerConfig.LAYER_ID)
    bridge = null
}

/**
 * Update the shader quad using 4 independent geographic corners.
 *
 * Each corner is projected to Mercator [0,1] and forwarded to native as a free
 * quad — the 4 corners do NOT have to form an axis-aligned rectangle.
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

    Log.i(
        TAG,
        "updateShaderBounds lngLat: " +
            "SW=$sw SE=$se NE=$ne NW=$nw"
    )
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
