package no.uio.ifi.in2000.team4.ui.screens.map.shader

import org.junit.Test

/**
 * Unit tests for the custom shader layer configuration.
 *
 * These tests verify the Kotlin-side contract for integrating a custom
 * OpenGL shader into MapLibre. The actual GL rendering is tested via
 * instrumented tests on a real device/emulator.
 */
class ShaderLayerConfigTest {

    @Test
    fun `layer ID is non-empty and uses expected prefix`() {
        val layerId = ShaderLayerConfig.LAYER_ID
        assert(layerId.isNotEmpty()) { "Layer ID must not be empty" }
        assert(layerId.startsWith("custom-")) { "Layer ID should start with 'custom-' prefix" }
    }

    @Test
    fun `native library name is non-empty`() {
        val libName = ShaderLayerConfig.NATIVE_LIB_NAME
        assert(libName.isNotEmpty()) { "Native library name must not be empty" }
    }

    @Test
    fun `vertex shader source contains gl_Position assignment`() {
        val vertexSource = ShaderLayerConfig.VERTEX_SHADER_SOURCE
        assert(vertexSource.contains("gl_Position")) {
            "Vertex shader must assign to gl_Position"
        }
    }

    @Test
    fun `vertex shader source contains version directive for GLES`() {
        val vertexSource = ShaderLayerConfig.VERTEX_SHADER_SOURCE
        assert(vertexSource.contains("#version")) {
            "Vertex shader should declare GLSL ES version"
        }
    }

    @Test
    fun `fragment shader source contains output color`() {
        val fragmentSource = ShaderLayerConfig.FRAGMENT_SHADER_SOURCE
        // GLES 3.0 uses custom out variable, GLES 2.0 uses gl_FragColor
        val hasOutput = fragmentSource.contains("gl_FragColor") ||
                fragmentSource.contains("out ") // out vec4 fragColor
        assert(hasOutput) {
            "Fragment shader must define an output color"
        }
    }

    @Test
    fun `fragment shader source contains version directive for GLES`() {
        val fragmentSource = ShaderLayerConfig.FRAGMENT_SHADER_SOURCE
        assert(fragmentSource.contains("#version")) {
            "Fragment shader should declare GLSL ES version"
        }
    }

    @Test
    fun `vertex shader has attribute for position`() {
        val vertexSource = ShaderLayerConfig.VERTEX_SHADER_SOURCE
        // GLES 3.0 uses 'in', GLES 2.0 uses 'attribute'
        val hasPositionAttr = vertexSource.contains("in vec2") ||
                vertexSource.contains("in vec3") ||
                vertexSource.contains("attribute vec2") ||
                vertexSource.contains("attribute vec3")
        assert(hasPositionAttr) {
            "Vertex shader must declare a position attribute"
        }
    }

    @Test
    fun `triangle vertices has correct number of components`() {
        val vertices = ShaderLayerConfig.TRIANGLE_VERTICES
        // A triangle needs 3 vertices, each with 2 components (x, y)
        assert(vertices.size == 6) {
            "Triangle vertices should have 6 floats (3 vertices * 2 components), got ${vertices.size}"
        }
    }

    @Test
    fun `triangle vertices are within normalized device coordinates`() {
        val vertices = ShaderLayerConfig.TRIANGLE_VERTICES
        for (v in vertices) {
            assert(v in -1.0f..1.0f) {
                "Vertex coordinate $v is outside NDC range [-1, 1]"
            }
        }
    }
}
