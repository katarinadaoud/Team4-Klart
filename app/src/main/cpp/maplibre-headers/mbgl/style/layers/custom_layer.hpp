#pragma once

#include <mbgl/style/layers/custom_layer_render_parameters.hpp>

#include <array>
#include <memory>

namespace mbgl {
namespace style {

/**
 * Interface for custom OpenGL layers rendered inside MapLibre.
 *
 * Vendored from maplibre-native include/mbgl/style/layers/custom_layer.hpp
 * Only the CustomLayerHost abstract class is needed for implementing
 * custom shader layers. The full CustomLayer (Layer subclass) is provided
 * by the MapLibre SDK at runtime.
 */
class CustomLayerHost {
public:
    virtual ~CustomLayerHost() = default;

    /**
     * Initialize any GL state needed by the custom layer.
     * Called once from the main thread when the GL context is active.
     */
    virtual void initialize() = 0;

    /**
     * Render the layer. Called once per frame.
     * Draw fragments with z=1 for opaque fragment culling.
     */
    virtual void render(const CustomLayerRenderParameters&) = 0;

    /**
     * Called when the GL context has been destroyed.
     * deinitialize() will NOT be called; initialize() will be called
     * again to prepare for a new render.
     */
    virtual void contextLost() = 0;

    /**
     * Destroy any GL state and deallocate resources.
     * Called once from the main thread when the GL context is active.
     */
    virtual void deinitialize() = 0;
};

} // namespace style
} // namespace mbgl
