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
import java.time.LocalDate
import java.time.ZoneId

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

    // the old function to maintain integrity

    suspend fun getForecastForNext24Hours(
        location: Coordinates,
        referenceTime: Instant,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<DayAreaTextForecast> {
        val bundle = getBundle()
        val point = location.toPoint()

        val todayDate: LocalDate = referenceTime.atZone(zone).toLocalDate()
        val tomorrowDate: LocalDate = todayDate.plusDays(1)

        // 1) Keep only forecasts whose polygon contains the location
        val relevantForecasts = bundle.forecasts.filter { it.coversPoint(point) }

        // 2) Group forecasts by area, keeping (startDate, body) pairs
        val areaForecasts = mutableMapOf<String, MutableList<Pair<LocalDate, String>>>()

        for (forecast in relevantForecasts) {
            val start = forecast.interval.start
            val startDate = start.atZone(zone).toLocalDate()
            areaForecasts
                .getOrPut(forecast.areaLabel) { mutableListOf() }
                .add(startDate to forecast.body)
        }

        // 3) For each area, pick the "today" and "tomorrow" texts
        val result = mutableListOf<DayAreaTextForecast>()

        for ((areaLabel, forecasts) in areaForecasts) {
            // Latest forecast whose start date is <= today
            val todayText = forecasts
                .filter { !it.first.isAfter(todayDate) }
                .maxByOrNull { it.first }
                ?.second

            // First forecast whose start date is exactly tomorrow
            val tomorrowText = forecasts
                .firstOrNull { it.first == tomorrowDate }
                ?.second

            if (todayText != null || tomorrowText != null) {
                val combinedText = buildString {
                    if (todayText != null) append("For i dag: $todayText")
                    if (todayText != null && tomorrowText != null) append("\n\n")
                    if (tomorrowText != null) append("Fra i morgen: $tomorrowText")
                }

                result.add(
                    TextForecast(
                        title = "Værvarsel for $areaLabel",
                        text = combinedText,
                        valid = Timespan("N/A", "N/A"),
                    )
                )
            }
        }

        return result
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

data class DayAreaTextForecast(
    val areaLabel: String,
    val title: String,
    val combinedBody: String,
)