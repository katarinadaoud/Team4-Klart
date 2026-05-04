package no.uio.ifi.in2000.team4.data.weather.repository

import android.util.Log
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.TextForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastFeatureDto
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastResponseDto
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import no.uio.ifi.in2000.team4.data.weather.model.Timespan
import org.maplibre.geojson.MultiPolygon
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import org.maplibre.turf.TurfJoins
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/**
 * Refactored repository for day-level text forecasts.
 *
 * Keeps the original public API:
 *  - [getForecastForNext24Hours]
 *
 * Internally uses DTOs:
 *  - [TextForecastResponseDto]
 *  - [TextForecastFeatureDto]
 *
 * Any user-facing wording ("For i dag", "Fra i morgen") is still created
 * here to preserve behavior; consider moving those to the UI layer later.
 */
class UIO_GPT_DayTextForecastRepository @Inject constructor(
    private val dataSource: TextForecastDataSource,
) {

    private companion object {
        private const val TAG = "DayTextForecastRepository"
    }

    /**
     * Public API kept identical to the original implementation.
     *
     * Note: Despite the name, the logic is effectively "today + tomorrow",
     * not strict 24 hours. This is preserved to avoid changing behavior.
     */
    suspend fun getForecastForNext24Hours(
        location: Coordinates,
        referenceTime: Instant,
    ): List<TextForecast> {
        val response = fetchForecastResponse() ?: return emptyList()

        val zoneId = ZoneId.systemDefault()
        val today = referenceTime.atZone(zoneId).toLocalDate()
        val tomorrow = today.plusDays(1)
        val endOfWindow = tomorrow.plusDays(1).atStartOfDay(zoneId).toInstant()

        val point = Point.fromLngLat(location.longitude, location.latitude)
        val areaForecasts: MutableMap<String, MutableList<AreaForecastEntry>> = mutableMapOf()

        buildAreaForecasts(
            response = response,
            point = point,
            zoneId = zoneId,
            referenceTime = referenceTime,
            endOfWindow = endOfWindow,
            areaForecasts = areaForecasts
        )

        return buildTextForecastsWithUiStrings(
            areaForecasts = areaForecasts,
            today = today,
            tomorrow = tomorrow
        )
    }

    /**
     * Fetches the raw forecast response from the data source, logging on failure.
     */
    private suspend fun fetchForecastResponse(): TextForecastResponseDto? {
        return try {
            dataSource.getTextForecast()
        } catch (e: Exception) {
            Log.e(TAG, "Fetch error", e)
            null
        }
    }

    /**
     * Builds a map of area name -> list of day-level forecast entries.
     */
    private fun buildAreaForecasts(
        response: TextForecastResponseDto,
        point: Point,
        zoneId: ZoneId,
        referenceTime: Instant,
        endOfWindow: Instant,
        areaForecasts: MutableMap<String, MutableList<AreaForecastEntry>>,
    ) {
        for (feature in response.features) {
            val props = feature.properties
            val areaName = props.area ?: props.name ?: continue
            val bodyText = props.text ?: continue

            val interval = feature.forecastWhen?.interval ?: continue
            val startTimeStr = interval.getOrNull(0) ?: continue
            val endTimeStr = interval.getOrNull(1)

            val isInside = isLocationInsideFeature(point, feature)
            if (!isInside) continue

            addForecastIfInWindow(
                startTimeStr = startTimeStr,
                endTimeStr = endTimeStr,
                zoneId = zoneId,
                referenceTime = referenceTime,
                endOfWindow = endOfWindow,
                areaName = areaName,
                bodyText = bodyText,
                areaForecasts = areaForecasts
            )
        }
    }

    /**
     * Checks whether the given [point] is inside the geometry of [feature].
     * Any geometry parsing errors are logged and treated as "not inside".
     */
    private fun isLocationInsideFeature(
        point: Point,
        feature: TextForecastFeatureDto,
    ): Boolean {
        return try {
            val geomType = feature.geometry.jsonObject["type"]?.jsonPrimitive?.content
            val geomStr = feature.geometry.toString()

            when (geomType) {
                "Polygon" -> TurfJoins.inside(point, Polygon.fromJson(geomStr))
                "MultiPolygon" -> {
                    MultiPolygon.fromJson(geomStr)
                        .polygons()
                        .any { TurfJoins.inside(point, it) }
                }

                else -> false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Geometry error", e)
            false
        }
    }

    /**
     * Parses the time interval and, if within the window, records it in [areaForecasts].
     */
    private fun addForecastIfInWindow(
        startTimeStr: String,
        endTimeStr: String?,
        zoneId: ZoneId,
        referenceTime: Instant,
        endOfWindow: Instant,
        areaName: String,
        bodyText: String,
        areaForecasts: MutableMap<String, MutableList<AreaForecastEntry>>,
    ) {
        try {
            val start = Instant.parse(startTimeStr)
            val end = endTimeStr?.let { Instant.parse(it) }

            val isWithinWindow =
                start.isBefore(endOfWindow) && (end == null || end.isAfter(referenceTime))

            if (isWithinWindow) {
                val startDate = start.atZone(zoneId).toLocalDate()
                val entries = areaForecasts.getOrPut(areaName) { mutableListOf() }
                entries.add(AreaForecastEntry(date = startDate, text = bodyText))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Time parsing failed: $startTimeStr - $endTimeStr", e)
        }
    }

    /**
     * Builds a list of [TextForecast] objects from the aggregated [areaForecasts],
     * preserving your original UI strings ("For i dag", "Fra i morgen", "Værvarsel for ...").
     */
    private fun buildTextForecastsWithUiStrings(
        areaForecasts: Map<String, List<AreaForecastEntry>>,
        today: LocalDate,
        tomorrow: LocalDate,
    ): List<TextForecast> {
        val result = mutableListOf<TextForecast>()

        for ((area, forecasts) in areaForecasts) {
            if (forecasts.isEmpty()) continue

            val todayText = forecasts
                .filter { !it.date.isAfter(today) }
                .maxByOrNull { it.date }
                ?.text

            val tomorrowText = forecasts
                .firstOrNull { it.date == tomorrow }
                ?.text

            if (todayText == null && tomorrowText == null) continue

            val combinedText = buildString {
                if (todayText != null) append("For i dag: $todayText")
                if (todayText != null && tomorrowText != null) append("\n\n")
                if (tomorrowText != null) append("Fra i morgen: $tomorrowText")
            }

            result.add(
                TextForecast(
                    title = "Værvarsel for $area",
                    text = combinedText,
                    // Use named arguments if your Timespan uses 'from'/'to'
                    valid = Timespan(from = "N/A", to = "N/A"),
                )
            )
        }

        return result
    }

    /**
     * Internal representation of an area forecast entry on a specific date.
     */
    private data class AreaForecastEntry(
        val date: LocalDate,
        val text: String,
    )
}
