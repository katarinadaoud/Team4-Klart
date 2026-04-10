#include <jni.h>
#include <GLES3/gl3.h>
#include <mbgl/style/layers/custom_layer.hpp>
#include <android/log.h>
#include <cstring>

#define LOG_TAG "CustomShader"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

static const GLchar* vertexShaderSource = R"GLSL(
attribute vec2 a_pos;
void main() {
    gl_Position = vec4(a_pos, 0.0, 1.0);
}
)GLSL";

static const GLchar* fragmentShaderSource = R"GLSL(
precision mediump float;
void main() {
    gl_FragColor = vec4(1.0, 0.0, 0.0, 1.0);
}
)GLSL";

static void checkShaderCompile(GLuint shader, const char* name) {
    GLint success = 0;
    glGetShaderiv(shader, GL_COMPILE_STATUS, &success);
    GLint logLen = 0;
    glGetShaderiv(shader, GL_INFO_LOG_LENGTH, &logLen);
    if (logLen > 0) {
        char* log = new char[logLen + 1];
        memset(log, 0, logLen + 1);
        glGetShaderInfoLog(shader, logLen, nullptr, log);
        if (!success) {
            LOGE("%s compile FAILED: %s", name, log);
        } else {
            LOGI("%s compiled OK (warnings: %s)", name, log);
        }
        delete[] log;
    } else if (!success) {
        LOGE("%s compile FAILED (no log)", name);
    } else {
        LOGI("%s compiled OK", name);
    }
}

static void checkProgramLink(GLuint prog) {
    GLint success = 0;
    glGetProgramiv(prog, GL_LINK_STATUS, &success);
    GLint logLen = 0;
    glGetProgramiv(prog, GL_INFO_LOG_LENGTH, &logLen);
    if (logLen > 0) {
        char* log = new char[logLen + 1];
        memset(log, 0, logLen + 1);
        glGetProgramInfoLog(prog, logLen, nullptr, log);
        if (!success) {
            LOGE("Program link FAILED: %s", log);
        } else {
            LOGI("Program linked OK (warnings: %s)", log);
        }
        delete[] log;
    } else if (!success) {
        LOGE("Program link FAILED (no log)");
    } else {
        LOGI("Program linked OK");
    }
}

class ExampleCustomLayerHost : public mbgl::style::CustomLayerHost {
public:
    void initialize() override {
        LOGI("initialize() called — deferring setup to first render()");
    }

    void setupGL() {
        LOGI("setupGL() called");
        LOGI("GL_VERSION: %s", glGetString(GL_VERSION));
        LOGI("GL_SHADING_LANGUAGE_VERSION: %s", glGetString(GL_SHADING_LANGUAGE_VERSION));

        program = glCreateProgram();
        vertexShader = glCreateShader(GL_VERTEX_SHADER);
        fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);

        glShaderSource(vertexShader, 1, &vertexShaderSource, nullptr);
        glCompileShader(vertexShader);
        checkShaderCompile(vertexShader, "vertex");
        glAttachShader(program, vertexShader);

        glShaderSource(fragmentShader, 1, &fragmentShaderSource, nullptr);
        glCompileShader(fragmentShader);
        checkShaderCompile(fragmentShader, "fragment");
        glAttachShader(program, fragmentShader);

        glLinkProgram(program);
        checkProgramLink(program);
        a_pos = glGetAttribLocation(program, "a_pos");
        LOGI("a_pos location: %d", a_pos);

        GLfloat triangle[] = {0.0f, 0.5f, 0.5f, -0.5f, -0.5f, -0.5f};
        glGenBuffers(1, &buffer);
        glBindBuffer(GL_ARRAY_BUFFER, buffer);
        glBufferData(GL_ARRAY_BUFFER, sizeof(triangle), triangle, GL_STATIC_DRAW);

        initialized = true;
    }

    void render(const mbgl::style::CustomLayerRenderParameters& /*params*/) override {
        if (!initialized) {
            setupGL();
        }
        if (!initialized) return;

        glUseProgram(program);
        glBindBuffer(GL_ARRAY_BUFFER, buffer);
        glEnableVertexAttribArray(a_pos);
        glVertexAttribPointer(a_pos, 2, GL_FLOAT, GL_FALSE, 0, nullptr);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 3);
    }

    void contextLost() override {
        LOGI("contextLost() called");
        initialized = false;
        program = 0;
    }

    void deinitialize() override {
        LOGI("deinitialize() called");
        if (program != 0) {
            glDeleteBuffers(1, &buffer);
            glDetachShader(program, vertexShader);
            glDetachShader(program, fragmentShader);
            glDeleteShader(vertexShader);
            glDeleteShader(fragmentShader);
            glDeleteProgram(program);
            program = 0;
        }
        initialized = false;
    }

private:
    bool initialized = false;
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
    LOGI("nativeCreateContext() called");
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
