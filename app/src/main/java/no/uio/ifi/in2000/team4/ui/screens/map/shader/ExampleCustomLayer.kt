package no.uio.ifi.in2000.team4.ui.screens.map.shader

class ExampleCustomLayer {
    external fun nativeCreateContext(): Long
    external fun nativeSetColor(red: Float, green: Float, blue: Float, alpha: Float)
    external fun nativeSetBounds(
        swX: Float, swY: Float,
        seX: Float, seY: Float,
        neX: Float, neY: Float,
        nwX: Float, nwY: Float,
    )
    external fun nativeSetTexture(width: Int, height: Int, pixels: ByteArray)

    companion object {
        const val NATIVE_LIB_NAME = ShaderLayerConfig.NATIVE_LIB_NAME

        fun loadLibrary() {
            System.loadLibrary(NATIVE_LIB_NAME)
        }
    }
}
