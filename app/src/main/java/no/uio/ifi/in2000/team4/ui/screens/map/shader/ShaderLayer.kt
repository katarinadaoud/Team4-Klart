package no.uio.ifi.in2000.team4.ui.screens.map.shader

import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CustomLayer

fun addShaderLayer(style: Style) {
    val bridge = ExampleCustomLayer()
    val host = bridge.nativeCreateContext()
    val layer = CustomLayer(ShaderLayerConfig.LAYER_ID, host)
    style.addLayer(layer)
}

fun removeShaderLayer(style: Style) {
    style.removeLayer(ShaderLayerConfig.LAYER_ID)
}
