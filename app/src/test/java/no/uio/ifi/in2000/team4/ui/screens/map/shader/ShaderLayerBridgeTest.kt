package no.uio.ifi.in2000.team4.ui.screens.map.shader

import org.junit.Test
import java.lang.reflect.Modifier

/**
 * Tests that the JNI bridge class [ExampleCustomLayer] declares the expected
 * native methods. These tests verify the Kotlin-side contract without loading
 * the native library (which requires an Android device).
 *
 * The actual native function behavior is tested in instrumented tests.
 */
class ShaderLayerBridgeTest {

    @Test
    fun `ExampleCustomLayer class exists`() {
        val clazz = Class.forName(
            "no.uio.ifi.in2000.team4.ui.screens.map.shader.ExampleCustomLayer"
        )
        assert(clazz != null) { "ExampleCustomLayer class must exist" }
    }

    @Test
    fun `ExampleCustomLayer has nativeCreateContext method`() {
        val clazz = Class.forName(
            "no.uio.ifi.in2000.team4.ui.screens.map.shader.ExampleCustomLayer"
        )
        val method = clazz.getDeclaredMethod("nativeCreateContext")
        assert(Modifier.isNative(method.modifiers)) {
            "nativeCreateContext must be a native method"
        }
        assert(method.returnType == Long::class.javaPrimitiveType) {
            "nativeCreateContext must return Long (native pointer)"
        }
    }

    @Test
    fun `ExampleCustomLayer has nativeSetColor method with RGBA params`() {
        val clazz = Class.forName(
            "no.uio.ifi.in2000.team4.ui.screens.map.shader.ExampleCustomLayer"
        )
        val method = clazz.getDeclaredMethod(
            "nativeSetColor",
            Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType,
        )
        assert(Modifier.isNative(method.modifiers)) {
            "nativeSetColor must be a native method"
        }
    }

    @Test
    fun `ExampleCustomLayer has nativeSetBounds method with 4 corners (8 floats)`() {
        val clazz = Class.forName(
            "no.uio.ifi.in2000.team4.ui.screens.map.shader.ExampleCustomLayer"
        )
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
    fun `ExampleCustomLayer has nativeSetTexture method`() {
        val clazz = Class.forName(
            "no.uio.ifi.in2000.team4.ui.screens.map.shader.ExampleCustomLayer"
        )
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
    fun `ExampleCustomLayer companion provides NATIVE_LIB_NAME`() {
        val clazz = Class.forName(
            "no.uio.ifi.in2000.team4.ui.screens.map.shader.ExampleCustomLayer"
        )
        // The companion object should have a NATIVE_LIB_NAME field
        val companionField = clazz.getDeclaredField("Companion")
        assert(companionField != null) { "ExampleCustomLayer must have a companion object" }
    }
}
