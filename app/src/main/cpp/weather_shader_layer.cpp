// Weather shader layer — MapLibre CustomLayer implementation.
//
// MapLibre's public Kotlin API does not expose a way to plug arbitrary GLSL
// into the render pipeline; the only escape hatch is CustomLayerHost, which
// is C++-only.  That's why this file exists — it wires a textured quad into
// MapLibre's render loop via CustomLayerHost's three lifecycle hooks
// (initialize, render, deinitialize) and exposes a small JNI surface so
// Kotlin can push new bounds and textures in.
//
// Rendering pipeline:
//   1. Kotlin hands 4 quad corners in MapLibre Mercator [0,1] tile-space.
//   2. Vertex shader multiplies each corner by `u_worldSize` (= 512 * 2^zoom)
//      to convert to tile-pixel coords — the only space MapLibre's
//      `projectionMatrix` understands.
//   3. `gl_Position = u_projectionMatrix * tilePos` takes us to clip space.
//   4. Fragment shader samples the uploaded PNG with a gaussian blur,
//      maps intensity through a radar colour ramp, and writes the pixel.
//
// Thread model: MapLibre guarantees all three lifecycle hooks run on the GL
// thread with the context current.  JNI setters are also called on the GL
// thread (via MapView.queueEvent from Kotlin), so there's no locking needed
// between the two sides — just "last writer wins" on the bounds and texture.

#include <jni.h>
#include <GLES3/gl3.h>
#include <mbgl/style/layers/custom_layer.hpp>
#include <android/log.h>
#include <cstring>
#include <cmath>

#define LOG_TAG "WeatherShaderLayer"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Vertex shader — GLSL ES 1.00 style (`attribute`/`varying`) for widest
// device compatibility; GLES 3.x accepts it without changes.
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

// Fragment shader — samples the PNG through a 25x25 gaussian kernel and
// maps the scalar intensity to a blue→purple radar colour ramp.  The blur
// hides the 2.5-km MEPS grid blockiness; the ramp matches yr.no's radar
// palette.
static const GLchar *fragmentShaderSource = R"GLSL(
precision mediump float;
varying vec2 v_texCoord;
uniform sampler2D u_weatherTexture;
uniform sampler2D u_nextWeatherTexture;
uniform float u_t;  // cross-fade blend factor: 0.0 = current, 1.0 = next

vec3 radarColor(float t) {
    vec3 c0 = vec3(0.51, 0.98, 0.99);
    vec3 c1 = vec3(0.20, 0.55, 0.95);
    vec3 c2 = vec3(0.67, 0.10, 0.85);
    vec3 c3 = vec3(0.71, 0.33, 1.00);
    vec3 c4 = vec3(0.1, 0.25, 0.70);

    if (t < 0.15) return c0;
    if (t < 0.18) return mix(c0, c1, (t - 0.15) / 0.03);
    if (t < 0.24) return c1;
    if (t < 0.36) return mix(c1, c2, (t - 0.24) / 0.12);
    if (t < 0.68) return mix(c2, c3, (t - 0.36) / 0.32);
    return mix(c3, c4, (t - 0.68) / 0.32);
}

// Single-pass gaussian, sigma = 5 px.  Expensive (625 taps) but fine at
// 1024x1024 with only one quad on screen.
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
    float tA = gaussian(u_weatherTexture, v_texCoord);
    float tB = gaussian(u_nextWeatherTexture, v_texCoord);
    float t  = mix(tA, tB, u_t);

    float alpha = min(smoothstep(0.08, 0.2, t), 0.5);
    gl_FragColor = vec4(radarColor(t), alpha);

//    float opacity = 1.0;
//    float intensity = texture2D(u_weatherTexture, v_texCoord).r;
//    if(intensity == 0.0) {
//        opacity = 0.0;
//    }
//
//    gl_FragColor = vec4(intensity, intensity, intensity, opacity);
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
    // Four quad corners in MapLibre Mercator [0,1] tile-space, set from
    // Kotlin via JNI.  Stored as 4 independent points (not a min/max
    // rectangle) so the layer can render non-axis-aligned quads if a
    // future PNG source is rendered in a non-Mercator projection.
    //
    // Initial values are a sensible no-op around southern Norway so the
    // first render before nativeSetBounds arrives still draws something
    // visible (together with the 1x1 fallback texture below).
    float swX = 0.5278f, swY = 0.2963f;
    float seX = 0.5333f, seY = 0.2963f;
    float neX = 0.5333f, neY = 0.2810f;
    float nwX = 0.5278f, nwY = 0.2810f;

    // Two textures for cross-fade animation.  textureId is the "current"
    // frame and nextTextureId is the "next" frame; the fragment shader
    // blends between them using blendFactor (0.0 = current, 1.0 = next).
    // Until the real PNGs arrive we bind a 1x1 placeholder so render()
    // has something valid to sample on both texture units.
    GLuint textureId = 0;
    GLuint nextTextureId = 0;
    float blendFactor = 0.0f;
    bool visible = true;
    bool hasTexture = false;

    // MapLibre calls initialize() before making the GL context current,
    // so we can't create shaders or buffers here — defer all GL setup to
    // the first render() call where the context is guaranteed current.
    void initialize() override {
        LOGI("initialize() called — deferring GL setup to first render()");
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
        loc_uNextWeatherTexture = glGetUniformLocation(program, "u_nextWeatherTexture");
        loc_uBlendFactor = glGetUniformLocation(program, "u_t");
        loc_uWorldSize = glGetUniformLocation(program, "u_worldSize");

        LOGI("Uniform locations: proj=%d tex=%d nextTex=%d blend=%d worldSize=%d",
             loc_uProjectionMatrix, loc_uWeatherTexture,
             loc_uNextWeatherTexture, loc_uBlendFactor, loc_uWorldSize);

        // Shader objects are only needed until the program is linked; GL
        // ref-counts them so it's safe to delete now.
        glDeleteShader(vs);
        glDeleteShader(fs);

        updateQuadBuffer();

        initialized = true;
    }

    // Rewrite the VBO with the current 4-corner quad.  Called on every
    // nativeSetBounds.  GL_DYNAMIC_DRAW because bounds change at runtime
    // (e.g. when a new PNG source loads).
    void updateQuadBuffer() {
        // Triangle-strip order: SW, SE, NW, NE.
        // Texture coord convention: (0,0) = top-left pixel (NW corner),
        // (1,1) = bottom-right pixel (SE corner) — matches standard PNG
        // pixel layout where row 0 is the top of the image.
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

    // 1x1 placeholder texture so the first frame(s) — before Kotlin
    // uploads the real PNG — have something valid to sample.  Without
    // this, the fragment shader samples texture id 0 and renders solid
    // black.  Kept as a safety net even though the real texture usually
    // arrives within ~30 ms of setupGL().
    void createFallbackTexture() {
        GLubyte pixel[] = {0};  // transparent black — no precipitation
        GLuint textures[2] = {textureId, nextTextureId};
        for (unsigned int &texture: textures) {
            if (texture == 0) {
                glGenTextures(1, &texture);
            }
            glBindTexture(GL_TEXTURE_2D, texture);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_LUMINANCE, 1, 1, 0,
                         GL_LUMINANCE, GL_UNSIGNED_BYTE, pixel);
        }
        textureId = textures[0];
        nextTextureId = textures[1];
        hasTexture = true;
        LOGI("Fallback textures created (two 1x1 placeholders)");
    }

    void render(const mbgl::style::CustomLayerRenderParameters &params) override {
        if (!initialized) {
            setupGL();
        }
        if (!initialized) return;
        if (!visible) return;

        if (!hasTexture) {
            createFallbackTexture();
        }

        glUseProgram(program);

        // MapLibre's projectionMatrix is double[16]; GL wants float[16].
        float matrix[16];
        for (int i = 0; i < 16; i++) {
            matrix[i] = static_cast<float>(params.projectionMatrix[i]);
        }
        glUniformMatrix4fv(loc_uProjectionMatrix, 1, GL_FALSE, matrix);

        // MapLibre's projectionMatrix expects tile-pixel coordinates where
        // the whole world is `512 * 2^zoom` pixels wide.  Upload it so the
        // vertex shader can scale its [0,1] Mercator inputs.
        float worldSize = 512.0f * static_cast<float>(pow(2.0, params.zoom));
        glUniform1f(loc_uWorldSize, worldSize);

        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, textureId);
        glUniform1i(loc_uWeatherTexture, 0);

        glActiveTexture(GL_TEXTURE1);
        glBindTexture(GL_TEXTURE_2D, nextTextureId);
        glUniform1i(loc_uNextWeatherTexture, 1);

        glUniform1f(loc_uBlendFactor, blendFactor);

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

    // contextLost() is called when the GL context is destroyed (e.g.
    // device goes to sleep).  All GL objects are implicitly gone; just
    // reset handles so the next render() rebuilds them via setupGL().
    void contextLost() override {
        LOGI("contextLost() called");
        initialized = false;
        program = 0;
        vbo = 0;
        textureId = 0;
        nextTextureId = 0;
        blendFactor = 0.0f;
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
        if (nextTextureId != 0) {
            glDeleteTextures(1, &nextTextureId);
            nextTextureId = 0;
        }
        blendFactor = 0.0f;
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
    GLint loc_uNextWeatherTexture = -1;
    GLint loc_uBlendFactor = -1;
    GLint loc_uWorldSize = -1;
};

// Single instance shared between JNI and MapLibre's CustomLayer.  The
// layer holds the host pointer and owns its lifetime once attached; this
// static back-pointer lets the JNI setters find it again without threading
// it through every call.  Only safe because there's exactly one weather
// layer in the app.
static WeatherShaderLayerHost *layerHost = nullptr;

extern "C" {

JNIEXPORT jlong JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_WeatherShaderBridge_nativeCreateContext(
        JNIEnv * /*env*/, jobject /*obj*/) {
    LOGI("nativeCreateContext() called");
    layerHost = new WeatherShaderLayerHost();
    return reinterpret_cast<jlong>(layerHost);
}

JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_WeatherShaderBridge_nativeSetBounds(
        JNIEnv * /*env*/, jobject /*obj*/,
        jfloat swX, jfloat swY,
        jfloat seX, jfloat seY,
        jfloat neX, jfloat neY,
        jfloat nwX, jfloat nwY) {
    if (!layerHost) {
        LOGE("nativeSetBounds called before layerHost was created");
        return;
    }
    layerHost->swX = swX;
    layerHost->swY = swY;
    layerHost->seX = seX;
    layerHost->seY = seY;
    layerHost->neX = neX;
    layerHost->neY = neY;
    layerHost->nwX = nwX;
    layerHost->nwY = nwY;

    LOGI("nativeSetBounds: SW(%.6f,%.6f) SE(%.6f,%.6f) NE(%.6f,%.6f) NW(%.6f,%.6f)",
         swX, swY, seX, seY, neX, neY, nwX, nwY);
    layerHost->updateQuadBuffer();
}

JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_WeatherShaderBridge_nativeSetTexture(
        JNIEnv *env, jobject /*obj*/,
        jint width, jint height, jbyteArray pixels) {
    if (!layerHost) return;

    jbyte *data = env->GetByteArrayElements(pixels, nullptr);
    jsize len = env->GetArrayLength(pixels);

    LOGI("nativeSetTexture: %dx%d, %d bytes", width, height, len);

    if (layerHost->textureId == 0) {
        glGenTextures(1, &layerHost->textureId);
    }
    glBindTexture(GL_TEXTURE_2D, layerHost->textureId);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

    // Greyscale PNG → single-channel LUMINANCE texture.  LUMINANCE is
    // deprecated in core GL but Android GLES 3.0 still accepts it, and
    // using it lets the shader read the value from `.r` without any
    // swizzling.
    glTexImage2D(GL_TEXTURE_2D, 0, GL_LUMINANCE, width, height, 0,
                 GL_LUMINANCE, GL_UNSIGNED_BYTE, data);

    layerHost->hasTexture = true;

    // JNI_ABORT = don't copy changes back; we only read the array.
    env->ReleaseByteArrayElements(pixels, data, JNI_ABORT);
    LOGI("Texture uploaded: id=%u", layerHost->textureId);
}

JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_WeatherShaderBridge_nativeSetNextTexture(
        JNIEnv *env, jobject /*obj*/,
        jint width, jint height, jbyteArray pixels) {
    if (!layerHost) return;

    jbyte *data = env->GetByteArrayElements(pixels, nullptr);
    jsize len = env->GetArrayLength(pixels);

    LOGI("nativeSetNextTexture: %dx%d, %d bytes", width, height, len);

    if (layerHost->nextTextureId == 0) {
        glGenTextures(1, &layerHost->nextTextureId);
    }
    glBindTexture(GL_TEXTURE_2D, layerHost->nextTextureId);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

    glTexImage2D(GL_TEXTURE_2D, 0, GL_LUMINANCE, width, height, 0,
                 GL_LUMINANCE, GL_UNSIGNED_BYTE, data);

    env->ReleaseByteArrayElements(pixels, data, JNI_ABORT);
    LOGI("Next texture uploaded: id=%u", layerHost->nextTextureId);
}

JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_WeatherShaderBridge_nativeSetBlendFactor(
        JNIEnv * /*env*/, jobject /*obj*/,
        jfloat t) {
    if (!layerHost) return;
    layerHost->blendFactor = t;
}

JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_WeatherShaderBridge_nativeSwapTextures(
        JNIEnv * /*env*/, jobject /*obj*/) {
    if (!layerHost) return;
    // Promote "next" to "current" — the GL texture IDs swap so the next
    // frame's pixels become the current sampling source without re-upload.
    GLuint tmp = layerHost->textureId;
    layerHost->textureId = layerHost->nextTextureId;
    layerHost->nextTextureId = tmp;
    layerHost->blendFactor = 0.0f;
    LOGI("Textures swapped: current=%u next=%u", layerHost->textureId, layerHost->nextTextureId);
}


JNIEXPORT void JNICALL
Java_no_uio_ifi_in2000_team4_ui_screens_map_shader_WeatherShaderBridge_nativeSetVisible(
        JNIEnv * /*env*/, jobject /*obj*/,
        jboolean vis) {
    if (!layerHost) return;
    layerHost->visible = vis;
    LOGI("Visible set to %d", vis);
}

} // extern "C"
