package no.uio.ifi.in2000.team4.ui.screens.map.shader

/**
 * JNI bridge to the weather shader [CustomLayer] implemented in
 * `weather_shader_layer.cpp`.
 *
 * This class is intentionally almost empty — its only job is to name the
 * native functions the C++ side defines, so the Kotlin and C++ sides can
 * reach each other through the JVM's `System.loadLibrary` machinery.  Any
 * real logic (GL setup, quad rendering, texture upload) lives in C++
 * because MapLibre's `CustomLayerHost` API is C++-only.
 *
 * Lifecycle:
 *   1. [loadLibrary] once at process start (see `MainActivity`).
 *   2. [nativeCreateContext] once per layer to allocate the C++ host.
 *   3. [nativeSetBounds] whenever the geographic footprint changes.
 *   4. [nativeSetTexture] whenever a new PNG is decoded.
 *
 * The JNI function names in the `.cpp` file encode this class's fully
 * qualified name — renaming or moving this class requires matching edits
 * to the C++ side or the native library will fail to link at runtime.
 */
class WeatherShaderBridge {

    /** Allocates the C++ [WeatherShaderLayerHost] and returns its pointer. */
    external fun nativeCreateContext(): Long

    /**
     * Set the 4 quad corners in MapLibre Mercator [0,1] tile-space.
     *
     * The 4 corners are passed as 8 floats rather than as a min/max
     * rectangle so the layer can in principle render non-axis-aligned
     * quads (e.g. PNGs from projections other than EPSG:3857).  For the
     * current Web-Mercator source the corners always collapse to a
     * rectangle, but keeping the free-form signature avoids a JNI
     * redesign later.
     */
    external fun nativeSetBounds(
        swX: Float, swY: Float,
        seX: Float, seY: Float,
        neX: Float, neY: Float,
        nwX: Float, nwY: Float,
    )

    /** Upload a greyscale PNG (one byte per pixel, row-major) to the current texture slot. */
    external fun nativeSetTexture(width: Int, height: Int, pixels: ByteArray)

    /** Upload a greyscale PNG to the *next* texture slot (cross-fade target). */
    external fun nativeSetNextTexture(width: Int, height: Int, pixels: ByteArray)

    /** Set the cross-fade blend factor: 0.0 = current texture, 1.0 = next texture. */
    external fun nativeSetBlendFactor(t: Float)

    /** Swap current and next texture IDs and reset blend factor to 0. */
    external fun nativeSwapTextures()

    /** Show or hide the shader layer. When hidden, render() returns immediately. */
    external fun nativeSetVisible(visible: Boolean)

    companion object {
        /** MapLibre style layer id used by this custom layer. */
        const val LAYER_ID = "weather-shader-layer"

        /** Name of the shared object built by `app/src/main/cpp/CMakeLists.txt`. */
        const val NATIVE_LIB_NAME = "weather-shader-layer"

        /** Must be called once at process start, before any instance is created. */
        fun loadLibrary() {
            System.loadLibrary(NATIVE_LIB_NAME)
        }
    }
}
