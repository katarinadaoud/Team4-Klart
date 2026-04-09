cmake_minimum_required(VERSION 3.22.1)
project("example-custom-layer")

add_library(
    example-custom-layer
    SHARED
    example_custom_layer.cpp
)

# Vendored MapLibre headers (CustomLayerHost interface only).
# The full MapLibre SDK is linked at runtime via the AAR.
target_include_directories(
    example-custom-layer
    PRIVATE ${CMAKE_SOURCE_DIR}/maplibre-headers
)

target_link_libraries(
    example-custom-layer
    GLESv3
    log
)
