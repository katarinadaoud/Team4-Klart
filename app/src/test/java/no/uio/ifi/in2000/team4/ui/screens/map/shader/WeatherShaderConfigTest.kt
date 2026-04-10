package no.uio.ifi.in2000.team4.ui.screens.map.shader

import org.junit.Test

class WeatherShaderConfigTest {

    @Test
    fun `vertex shader uses projectionMatrix uniform`() {
        val source = WeatherShaderConfig.VERTEX_SHADER_SOURCE
        assert(source.contains("u_projectionMatrix")) {
            "Vertex shader must use u_projectionMatrix uniform"
        }
    }

    @Test
    fun `vertex shader transforms position by projection matrix`() {
        val source = WeatherShaderConfig.VERTEX_SHADER_SOURCE
        assert(source.contains("u_projectionMatrix") && source.contains("gl_Position")) {
            "Vertex shader must multiply position by projection matrix"
        }
    }

    @Test
    fun `fragment shader samples weather texture`() {
        val source = WeatherShaderConfig.FRAGMENT_SHADER_SOURCE
        assert(source.contains("u_weatherTexture") || source.contains("texture2D")) {
            "Fragment shader must sample a weather data texture"
        }
    }

    @Test
    fun `fragment shader has bounds uniforms`() {
        val source = WeatherShaderConfig.FRAGMENT_SHADER_SOURCE
        // Bounds can be in vertex or fragment shader
        val allSource = WeatherShaderConfig.VERTEX_SHADER_SOURCE + WeatherShaderConfig.FRAGMENT_SHADER_SOURCE
        val hasBounds = allSource.contains("u_boundsMin") || allSource.contains("u_bounds")
        assert(hasBounds) {
            "Shader must have bounds uniforms for geographic positioning"
        }
    }

    @Test
    fun `quad vertices has 4 corners with position and texcoord`() {
        val vertices = WeatherShaderConfig.QUAD_VERTICES
        // 4 vertices, each with: x, y (Mercator position) + u, v (texture coord) = 4 floats
        // Total: 4 * 4 = 16 floats
        assert(vertices.size == 16) {
            "Quad should have 16 floats (4 vertices * 4 components), got ${vertices.size}"
        }
    }

    @Test
    fun `quad texture coordinates cover full 0 to 1 range`() {
        val vertices = WeatherShaderConfig.QUAD_VERTICES
        // Extract tex coords (every 3rd and 4th float in groups of 4)
        val texCoords = (0 until vertices.size step 4).flatMap { i ->
            listOf(vertices[i + 2], vertices[i + 3])
        }
        assert(texCoords.min() == 0.0f) { "Tex coords should include 0.0" }
        assert(texCoords.max() == 1.0f) { "Tex coords should include 1.0" }
    }
}
