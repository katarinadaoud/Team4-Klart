package no.uio.ifi.in2000.team4.data.weather.datasource

import kotlinx.serialization.Serializable

/**
 * A simple (lng, lat) pair in WGS84 degrees.
 */
@Serializable
data class LngLat(val lng: Double, val lat: Double)

/**
 * A single animation frame: a timestamp and the CDN url of the greyscale PNG.
 */
@Serializable
data class WeatherFrame(
    val time: String,
    val url: String,
)

/**
 * API response describing a weather animation sequence.
 *
 * Bounds are shared by every frame — each PNG was rendered from the same
 * WMS bbox in EPSG:3857.  The 4 render corners are derived by
 * [WeatherTextureDatasource] from [Bounds.southWest] and [Bounds.northEast].
 *
 * When the API only returns one frame, the animation path degrades
 * gracefully: the shader just holds a single texture with no fading.
 */
@Serializable
data class WeatherAnimationSource(
    val layer: String,
    val bounds: Bounds,
    val frames: List<WeatherFrame>,
)

@Serializable
data class Bounds(
    val southWest: LngLat,
    val northEast: LngLat,
)