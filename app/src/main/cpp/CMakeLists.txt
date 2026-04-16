cmake_minimum_required(VERSION 3.22.1)
project("weather-shader-layer")

# Shared library loaded at runtime via WeatherShaderBridge.loadLibrary().
# The library name here must match WeatherShaderBridge.NATIVE_LIB_NAME.
add_library(
    weather-shader-layer
    SHARED
    weather_shader_layer.cpp
)

# Vendored MapLibre headers (CustomLayerHost interface only).
# The full MapLibre SDK is linked at runtime via the AAR.
target_include_directories(
    weather-shader-layer
    PRIVATE ${CMAKE_SOURCE_DIR}/maplibre-headers
)

target_link_libraries(
    weather-shader-layer
    GLESv3
    log
)
