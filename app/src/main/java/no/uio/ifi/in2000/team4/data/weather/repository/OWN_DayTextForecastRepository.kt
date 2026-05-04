package no.uio.ifi.in2000.team4.data.weather.repository

import android.util.Log
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.TextForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastFeatureDto
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastResponseDto
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import no.uio.ifi.in2000.team4.data.weather.model.TextForecastBundle
import org.maplibre.geojson.MultiPolygon
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import org.maplibre.turf.TurfJoins
import java.time.Instant

class OWN_DayTextForecastRepository(
    private val dataSource: TextForecastDataSource,
) {

    // The public function that should be used.

    suspend fun textForecastsForLocation(
        location: Coordinates,
    ): List<TextForecast> {
        val bundle = getBundle()
        val point = location.toPoint()
        return bundle.forecasts.filter { it.coversPoint(point) }
    }


    private suspend fun getBundle(): TextForecastBundle {
        val response = dataSource.getTextForecast()
        return response.toBundle()
    }

    private fun TextForecastResponseDto.toBundle(): TextForecastBundle =
        TextForecastBundle(
            language = lang,
            publishedAt = lastChange?.let(::parseInstantOrNull),
            forecasts = features.mapNotNull { it.toForecastOrNull() },
        )

    private fun TextForecastFeatureDto.toForecastOrNull(): TextForecast? {
        val areaLabel = properties.area ?: return null
        val title = properties.title ?: return null
        val body = properties.text ?: return null

        val rawInterval = forecastWhen?.interval ?: return null
        val startStr = rawInterval.getOrNull(0) ?: return null
        val endStr = rawInterval.getOrNull(1) ?: return null
        val start = parseInstantOrNull(startStr) ?: return null
        val end = parseInstantOrNull(endStr) ?: return null

        return TextForecast(
            areaLabel = areaLabel,
            title = title,
            body = body,
            interval = start..end,
            polygon = geometry,
        )
    }

    /** Point-in-polygon check using MapLibre/Turf. */
    private fun TextForecast.coversPoint(point: Point): Boolean = try {
        val type = polygon.jsonObject["type"]?.jsonPrimitive?.content
        val json = polygon.toString()
        when (type) {
            "Polygon" -> TurfJoins.inside(point, Polygon.fromJson(json))
            "MultiPolygon" -> MultiPolygon.fromJson(json).polygons()
                .any { TurfJoins.inside(point, it) }

            else -> false
        }
    } catch (e: Exception) {
        Log.e("TextForecast", "Geometry error for $areaLabel", e)
        false
    }

    private fun Coordinates.toPoint(): Point = Point.fromLngLat(longitude, latitude)

    private fun parseInstantOrNull(raw: String): Instant? = try {
        Instant.parse(raw)
    } catch (e: Exception) {
        Log.e("TextForecast", "Time parse failed: $raw", e)
        null
    }
}
