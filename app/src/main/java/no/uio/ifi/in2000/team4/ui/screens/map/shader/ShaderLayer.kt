package no.uio.ifi.in2000.team4.ui.screens.map.shader

import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CustomLayer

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

fun updateShaderBounds(topLeftLng: Double, topLeftLat: Double,
                       bottomRightLng: Double, bottomRightLat: Double) {
    val min = MercatorCoordinate.fromLngLat(topLeftLng, topLeftLat)
    val max = MercatorCoordinate.fromLngLat(bottomRightLng, bottomRightLat)
    bridge?.nativeSetBounds(
        min.x.toFloat(), min.y.toFloat(),
        max.x.toFloat(), max.y.toFloat()
    )
}

fun updateShaderTexture(width: Int, height: Int, greyscalePixels: ByteArray) {
    bridge?.nativeSetTexture(width, height, greyscalePixels)
}
