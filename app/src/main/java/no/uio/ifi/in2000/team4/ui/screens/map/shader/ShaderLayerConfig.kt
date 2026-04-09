package no.uio.ifi.in2000.team4.ui.screens.map.shader

object ShaderLayerConfig {
    const val LAYER_ID = "custom-shader-layer"
    const val NATIVE_LIB_NAME = "example-custom-layer"

    val VERTEX_SHADER_SOURCE = """
        #version 300 es
        in vec2 a_pos;
        void main() {
            gl_Position = vec4(a_pos, 0.0, 1.0);
        }
    """.trimIndent()

    val FRAGMENT_SHADER_SOURCE = """
        #version 300 es
        precision mediump float;
        out vec4 fragColor;
        void main() {
            fragColor = vec4(0.0, 0.5, 0.0, 0.5);
        }
    """.trimIndent()

    val TRIANGLE_VERTICES = floatArrayOf(
        0.0f, 0.5f,    // top center
        0.5f, -0.5f,   // bottom right
        -0.5f, -0.5f   // bottom left
    )
}
