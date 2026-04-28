#pragma once

#include <array>
#include <memory>

namespace mbgl {

class PaintParameters;

namespace style {

/**
 * Parameters that define the current camera position for a
 * CustomLayerHost::render() function.
 *
 * Vendored from maplibre-native include/mbgl/style/layers/custom_layer_render_parameters.hpp
 */
struct CustomLayerRenderParameters {
    double width;
    double height;
    double latitude;
    double longitude;
    double zoom;
    double bearing;
    double pitch;
    double fieldOfView;
    std::array<double, 16> projectionMatrix;
};

} // namespace style
} // namespace mbgl
