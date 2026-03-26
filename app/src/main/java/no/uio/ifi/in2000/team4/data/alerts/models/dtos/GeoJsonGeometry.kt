package no.uio.ifi.in2000.team4.data.alerts.models.dtos

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * GeoJSON geometry from the Meteoalarm FeatureCollection response.
 * Coordinates are kept as raw [JsonElement] to support both Polygon
 * and MultiPolygon without separate model classes.
 */
@Serializable
data class GeoJsonGeometry(
    val type: String,
    val coordinates: JsonElement,
)
