package no.uio.ifi.in2000.team4.ui.screens.map.shader

object WeatherShaderConfig {

    val VERTEX_SHADER_SOURCE = """
        attribute vec2 a_pos;
        attribute vec2 a_texCoord;
        uniform mat4 u_projectionMatrix;
        varying vec2 v_texCoord;
        void main() {
            gl_Position = u_projectionMatrix * vec4(a_pos, 0.0, 1.0);
            v_texCoord = a_texCoord;
        }
    """.trimIndent()

    val FRAGMENT_SHADER_SOURCE = """
        precision mediump float;
        varying vec2 v_texCoord;
        uniform sampler2D u_weatherTexture;
        uniform vec2 u_boundsMin;
        uniform vec2 u_boundsMax;
        void main() {
            float value = texture2D(u_weatherTexture, v_texCoord).r;
            vec3 color = mix(vec3(0.0, 0.0, 1.0), vec3(1.0, 0.0, 0.0), value);
            gl_FragColor = vec4(color, value > 0.01 ? 0.6 : 0.0);
        }
    """.trimIndent()

    // Quad vertices: x, y (unit square, scaled to bounds at runtime), u, v (texture coords)
    // Drawn as triangle strip: bottom-left, bottom-right, top-left, top-right
    val QUAD_VERTICES = floatArrayOf(
        0.0f, 1.0f, 0.0f, 1.0f,  // bottom-left  (pos, texcoord)
        1.0f, 1.0f, 1.0f, 1.0f,  // bottom-right
        0.0f, 0.0f, 0.0f, 0.0f,  // top-left
        1.0f, 0.0f, 1.0f, 0.0f,  // top-right
    )
}
