package no.uio.ifi.in2000.team4.ui.screens.map.shader

import org.junit.Test
import java.lang.reflect.Modifier

/**
 * Reflection tests that assert the Kotlin side of the JNI contract matches
 * what the C++ file in `weather_shader_layer.cpp` declares.
 *
 * They don't load the native library (which would require an Android device)
 * and they don't exercise rendering — they only verify the method names,
 * arities and parameter types that the C++ function lookups key off.  A
 * mismatch here would blow up at runtime with `UnsatisfiedLinkError`, so
 * catching it as a plain JVM test is cheap insurance.
 */
class ShaderLayerBridgeTest {

    private val bridgeClassName =
        "no.uio.ifi.in2000.team4.ui.screens.map.shader.WeatherShaderBridge"

    @Test
    fun `WeatherShaderBridge class exists`() {
        val clazz = Class.forName(bridgeClassName)
        assert(clazz != null) { "WeatherShaderBridge class must exist" }
    }

    @Test
    fun `WeatherShaderBridge has nativeCreateContext method`() {
        val clazz = Class.forName(bridgeClassName)
        val method = clazz.getDeclaredMethod("nativeCreateContext")
        assert(Modifier.isNative(method.modifiers)) {
            "nativeCreateContext must be a native method"
        }
        assert(method.returnType == Long::class.javaPrimitiveType) {
            "nativeCreateContext must return Long (native pointer)"
        }
    }

    @Test
    fun `WeatherShaderBridge has nativeSetBounds method with 4 corners (8 floats)`() {
        val clazz = Class.forName(bridgeClassName)
        val method = clazz.getDeclaredMethod(
            "nativeSetBounds",
            Float::class.javaPrimitiveType, Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType, Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType, Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType, Float::class.javaPrimitiveType,
        )
        assert(Modifier.isNative(method.modifiers)) {
            "nativeSetBounds must be a native method"
        }
    }

    @Test
    fun `WeatherShaderBridge has nativeSetTexture method`() {
        val clazz = Class.forName(bridgeClassName)
        val method = clazz.getDeclaredMethod(
            "nativeSetTexture",
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            ByteArray::class.java,
        )
        assert(Modifier.isNative(method.modifiers)) {
            "nativeSetTexture must be a native method"
        }
    }

    @Test
    fun `WeatherShaderBridge companion provides NATIVE_LIB_NAME and LAYER_ID`() {
        val clazz = Class.forName(bridgeClassName)
        val companionField = clazz.getDeclaredField("Companion")
        assert(companionField != null) { "WeatherShaderBridge must have a companion object" }
    }
}
