#include <jni.h>
#include <GLES3/gl3.h>
#include <mbgl/style/layers/custom_layer.hpp>
#include <cstring>
#include <string>

static const GLchar* vertexShaderSource = R"GLSL(#version 300 es
in vec2 a_pos;
void main() {
    gl_Position = vec4(a_pos, 0.0, 1.0);
}
)GLSL";

static const GLchar* fragmentShaderSource = R"GLSL(#version 300 es
precision mediump float;
out vec4 fragColor;
void main() {
    fragColor = vec4(0.0, 0.5, 0.0, 0.5);
}
)GLSL";

class ExampleCustomLayerHost : public mbgl::style::CustomLayerHost {
public:
    void initialize() override {
        program = glCreateProgram();
        vertexShader = glCreateShader(GL_VERTEX_SHADER);
        fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);

        glShaderSource(vertexShader, 1, &vertexShaderSource, nullptr);
        glCompileShader(vertexShader);
        glAttachShader(program, vertexShader);

        glShaderSource(fragmentShader, 1, &fragmentShaderSource, nullptr);
        glCompileShader(fragmentShader);
        glAttachShader(program, fragmentShader);

        glLinkProgram(program);
        a_pos = glGetAttribLocation(program, "a_pos");

        GLfloat triangle[] = {0.0f, 0.5f, 0.5f, -0.5f, -0.5f, -0.5f};
        glGenBuffers(1, &buffer);
        glBindBuffer(GL_ARRAY_BUFFER, buffer);
        glBufferData(GL_ARRAY_BUFFER, sizeof(triangle), triangle, GL_STATIC_DRAW);
    }

    void render(const mbgl::style::CustomLayerRenderParameters& /*params*/) override {
        glUseProgram(program);
        glBindBuffer(GL_ARRAY_BUFFER, buffer);
        glEnableVertexAttribArray(a_pos);
        glVertexAttribPointer(a_pos, 2, GL_FLOAT, GL_FALSE, 0, nullptr);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 3);
    }

    void contextLost() override {}

    void deinitialize() override {
        if (program != 0) {
            glDeleteBuffers(1, &buffer);
            glDetachShader(program, vertexShader);
            glDetachShader(program, fragmentShader);
            glDeleteShader(vertexShader);
            glDeleteShader(fragmentShader);
            glDeleteProgram(program);
            program = 0;
        }
    }

private:
    GLuint program = 0;
    GLuint vertexShader = 0;
    GLuint fragmentShader = 0;
    GLuint buffer = 0;
    GLint a_pos = 0;
};

static ExampleCustomLayerHost* layerHost = nullptr;

extern "C" {

JNIEXPORT jlong JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_ExampleCustomLayer_nativeCreateContext(
        JNIEnv* /*env*/, jobject /*obj*/) {
    layerHost = new ExampleCustomLayerHost();
    return reinterpret_cast<jlong>(layerHost);
}

JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_ExampleCustomLayer_nativeSetColor(
        JNIEnv* /*env*/, jobject /*obj*/,
        jfloat /*red*/, jfloat /*green*/, jfloat /*blue*/, jfloat /*alpha*/) {
    // TODO: implement runtime color change
}

} // extern "C"
