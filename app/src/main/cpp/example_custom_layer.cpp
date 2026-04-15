#include <jni.h>
#include <GLES3/gl3.h>
#include <mbgl/style/layers/custom_layer.hpp>
#include <android/log.h>
#include <cstring>
#include <cmath>

#define LOG_TAG "CustomShader"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Weather shader: renders a textured quad positioned by geographic bounds
// using MapLibre's projectionMatrix to map tile-pixel coords → screen space.
// MapLibre's projectionMatrix expects coordinates in tile-pixel space
// where the world is 512 * 2^zoom pixels wide, NOT [0,1] Mercator.
static const GLchar *vertexShaderSource = R"GLSL(
attribute vec2 a_pos;
attribute vec2 a_texCoord;
uniform mat4 u_projectionMatrix;
uniform float u_worldSize;
varying vec2 v_texCoord;
void main() {
    vec2 tilePos = a_pos * u_worldSize;
    gl_Position = u_projectionMatrix * vec4(tilePos, 0.0, 1.0);
    v_texCoord = a_texCoord;
}
)GLSL";

static const GLchar *fragmentShaderSource = R"GLSL(
precision mediump float;
varying vec2 v_texCoord;
uniform sampler2D u_weatherTexture;

vec3 radarColor(float t) {
    vec3 c0 = vec3(0.53, 0.52, 0.98);
    vec3 c1 = vec3(0.20, 0.55, 0.95);
    vec3 c2 = vec3(0.10, 0.25, 0.85);
    vec3 c3 = vec3(0.55, 0.15, 0.85);
    vec3 c4 = vec3(0.90, 0.25, 0.70);

    if (t < 0.18) return mix(c1, c2, 0.45);
    if (t < 0.35) return mix(c1, c2, (t - 0.25) / 0.25);
    if (t < 0.63) return mix(c2, c3, (t - 0.50) / 0.25);
                  return mix(c3, c4, (t - 0.75) / 0.25);
}

// Fake gaussian (single pass)
float gaussian(sampler2D tex, vec2 uv) {
    vec2 s = 1.0 / vec2(1024.0, 1024.0);
    float sum = 0.0;
    float weightSum = 0.0;
    float sigma = 5.0;

    for (int x = -12; x <= 12; x++) {
        for (int y = -12; y <= 12; y++) {
            float fx = float(x);
            float fy = float(y);
            float w = exp(-(fx*fx + fy*fy) / (2.0 * sigma * sigma));
            sum += texture2D(tex, uv + s * vec2(fx, fy)).r * w;
            weightSum += w;
        }
    }

    return sum / weightSum;
}

void main() {
    float t = gaussian(u_weatherTexture, v_texCoord);

    float alpha = min(smoothstep(0.08, 0.45, t), 0.725);
    gl_FragColor = vec4(radarColor(t), alpha);
}
)GLSL";

static void checkShaderCompile(GLuint shader, const char *name) {
    GLint success = 0;
    glGetShaderiv(shader, GL_COMPILE_STATUS, &success);
    GLint logLen = 0;
    glGetShaderiv(shader, GL_INFO_LOG_LENGTH, &logLen);
    if (logLen > 0) {
        char *log = new char[logLen + 1];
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
        char *log = new char[logLen + 1];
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

class WeatherShaderLayerHost : public mbgl::style::CustomLayerHost {
public:
    // Four quad corners in Mercator [0,1] coordinates, set from Kotlin via JNI.
    // These do NOT have to form an axis-aligned rectangle — the PNG may come
    // from a projection that is a trapezoid in lng/lat.
    // Order: SW (uv 0,1), SE (uv 1,1), NE (uv 1,0), NW (uv 0,0).
    // Sensible defaults around southern Norway until nativeSetBounds is called.
    float swX = 0.5278f, swY = 0.2963f;
    float seX = 0.5333f, seY = 0.2963f;
    float neX = 0.5333f, neY = 0.2810f;
    float nwX = 0.5278f, nwY = 0.2810f;

    // Texture data, set from Kotlin via JNI before first render
    GLuint textureId = 0;
    bool hasTexture = false;

    void initialize() override {
        LOGI("initialize() called — deferring setup to first render()");
    }

    void setupGL() {
        LOGI("setupGL() called");
        LOGI("GL_VERSION: %s", glGetString(GL_VERSION));

        program = glCreateProgram();
        GLuint vs = glCreateShader(GL_VERTEX_SHADER);
        GLuint fs = glCreateShader(GL_FRAGMENT_SHADER);

        glShaderSource(vs, 1, &vertexShaderSource, nullptr);
        glCompileShader(vs);
        checkShaderCompile(vs, "vertex");
        glAttachShader(program, vs);

        glShaderSource(fs, 1, &fragmentShaderSource, nullptr);
        glCompileShader(fs);
        checkShaderCompile(fs, "fragment");
        glAttachShader(program, fs);

        glLinkProgram(program);
        checkProgramLink(program);

        loc_aPos = glGetAttribLocation(program, "a_pos");
        loc_aTexCoord = glGetAttribLocation(program, "a_texCoord");
        loc_uProjectionMatrix = glGetUniformLocation(program, "u_projectionMatrix");
        loc_uWeatherTexture = glGetUniformLocation(program, "u_weatherTexture");
        loc_uWorldSize = glGetUniformLocation(program, "u_worldSize");

        LOGI("Uniform locations: proj=%d tex=%d worldSize=%d",
             loc_uProjectionMatrix, loc_uWeatherTexture, loc_uWorldSize);

        glDeleteShader(vs);
        glDeleteShader(fs);

        // Build quad vertex data: positions in Mercator coords + texture coords
        // Will be updated when bounds change
        updateQuadBuffer();

        initialized = true;
    }

    void updateQuadBuffer() {
        // Triangle-strip order: SW, SE, NW, NE.
        // Texture coord convention: (0,0) = top-left pixel (NW corner),
        // (1,1) = bottom-right pixel (SE corner).
        // Each vertex: x(Mercator), y(Mercator), u(tex), v(tex).
        GLfloat quad[] = {
                swX, swY, 0.0f, 1.0f,  // SW
                seX, seY, 1.0f, 1.0f,  // SE
                nwX, nwY, 0.0f, 0.0f,  // NW
                neX, neY, 1.0f, 0.0f,  // NE
        };

        if (vbo == 0) {
            glGenBuffers(1, &vbo);
        }
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, sizeof(quad), quad, GL_DYNAMIC_DRAW);

        LOGI("Quad corners mercator: SW(%.6f,%.6f) SE(%.6f,%.6f) NE(%.6f,%.6f) NW(%.6f,%.6f)",
             swX, swY, seX, seY, neX, neY, nwX, nwY);
    }

    void createFallbackTexture() {
        // 1x1 bright-red pixel so the quad is visible without real weather data
        GLubyte pixel[] = {255};  // full white in LUMINANCE → maps to red via fragment shader
        if (textureId == 0) {
            glGenTextures(1, &textureId);
        }
        glBindTexture(GL_TEXTURE_2D, textureId);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_LUMINANCE, 1, 1, 0,
                     GL_LUMINANCE, GL_UNSIGNED_BYTE, pixel);
        hasTexture = true;
        LOGI("Fallback texture created (1x1 red placeholder)");
    }

    void render(const mbgl::style::CustomLayerRenderParameters &params) override {
        if (!initialized) {
            setupGL();
        }
        if (!initialized) return;

        // Fallback: create a 1x1 red placeholder texture so the quad is visible
        // even before real weather data is uploaded
        if (!hasTexture) {
            createFallbackTexture();
        }

        glUseProgram(program);

        // Pass the projection matrix from MapLibre
        // CustomLayerRenderParameters.projectionMatrix is double[16], GL needs float[16]
        float matrix[16];
        for (int i = 0; i < 16; i++) {
            matrix[i] = static_cast<float>(params.projectionMatrix[i]);
        }
        glUniformMatrix4fv(loc_uProjectionMatrix, 1, GL_FALSE, matrix);

        // World size: MapLibre's projectionMatrix expects tile-pixel coordinates
        // where the world is 512 * 2^zoom pixels wide
        float worldSize = 512.0f * static_cast<float>(pow(2.0, params.zoom));
        glUniform1f(loc_uWorldSize, worldSize);

        // Bind weather texture
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, textureId);
        glUniform1i(loc_uWeatherTexture, 0);

        // Draw quad
        glBindBuffer(GL_ARRAY_BUFFER, vbo);

        glEnableVertexAttribArray(loc_aPos);
        glVertexAttribPointer(loc_aPos, 2, GL_FLOAT, GL_FALSE, 4 * sizeof(GLfloat), (void *) 0);

        glEnableVertexAttribArray(loc_aTexCoord);
        glVertexAttribPointer(loc_aTexCoord, 2, GL_FLOAT, GL_FALSE, 4 * sizeof(GLfloat),
                              (void *) (2 * sizeof(GLfloat)));

        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);

        glDisable(GL_BLEND);
        glDisableVertexAttribArray(loc_aPos);
        glDisableVertexAttribArray(loc_aTexCoord);
    }

    void contextLost() override {
        LOGI("contextLost() called");
        initialized = false;
        program = 0;
        vbo = 0;
        textureId = 0;
        hasTexture = false;
    }

    void deinitialize() override {
        LOGI("deinitialize() called");
        if (program != 0) {
            glDeleteProgram(program);
            program = 0;
        }
        if (vbo != 0) {
            glDeleteBuffers(1, &vbo);
            vbo = 0;
        }
        if (textureId != 0) {
            glDeleteTextures(1, &textureId);
            textureId = 0;
        }
        initialized = false;
        hasTexture = false;
    }

private:
    bool initialized = false;
    GLuint program = 0;
    GLuint vbo = 0;

    GLint loc_aPos = -1;
    GLint loc_aTexCoord = -1;
    GLint loc_uProjectionMatrix = -1;
    GLint loc_uWeatherTexture = -1;
    GLint loc_uWorldSize = -1;
};

static WeatherShaderLayerHost *layerHost = nullptr;

extern "C" {

JNIEXPORT jlong JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_ExampleCustomLayer_nativeCreateContext(
        JNIEnv * /*env*/, jobject /*obj*/) {
    LOGI("nativeCreateContext() called");
    layerHost = new WeatherShaderLayerHost();
    return reinterpret_cast<jlong>(layerHost);
}

JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_ExampleCustomLayer_nativeSetColor(
        JNIEnv * /*env*/, jobject /*obj*/,
        jfloat /*red*/, jfloat /*green*/, jfloat /*blue*/, jfloat /*alpha*/) {
    // Unused for weather shader — kept for API compatibility
}

JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_ExampleCustomLayer_nativeSetBounds(
        JNIEnv * /*env*/, jobject /*obj*/,
        jfloat swX, jfloat swY,
        jfloat seX, jfloat seY,
        jfloat neX, jfloat neY,
        jfloat nwX, jfloat nwY) {
    if (!layerHost) {
        LOGE("nativeSetBounds called before layerHost was created");
        return;
    }
    layerHost->swX = swX; layerHost->swY = swY;
    layerHost->seX = seX; layerHost->seY = seY;
    layerHost->neX = neX; layerHost->neY = neY;
    layerHost->nwX = nwX; layerHost->nwY = nwY;

    LOGI("nativeSetBounds: SW(%.6f,%.6f) SE(%.6f,%.6f) NE(%.6f,%.6f) NW(%.6f,%.6f)",
         swX, swY, seX, seY, neX, neY, nwX, nwY);
    layerHost->updateQuadBuffer();
}

JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_ExampleCustomLayer_nativeSetTexture(
        JNIEnv *env, jobject /*obj*/,
        jint width, jint height, jbyteArray pixels) {
    if (!layerHost) return;

    jbyte *data = env->GetByteArrayElements(pixels, nullptr);
    jsize len = env->GetArrayLength(pixels);

    LOGI("nativeSetTexture: %dx%d, %d bytes", width, height, len);

    // Create or update GL texture
    if (layerHost->textureId == 0) {
        glGenTextures(1, &layerHost->textureId);
    }
    glBindTexture(GL_TEXTURE_2D, layerHost->textureId);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

    // Greyscale PNG → single channel (GL_LUMINANCE)
    glTexImage2D(GL_TEXTURE_2D, 0, GL_LUMINANCE, width, height, 0,
                 GL_LUMINANCE, GL_UNSIGNED_BYTE, data);

    layerHost->hasTexture = true;

    env->ReleaseByteArrayElements(pixels, data, JNI_ABORT);
    LOGI("Texture uploaded: id=%u", layerHost->textureId);
}

} // extern "C"
