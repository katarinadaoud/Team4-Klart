package no.uio.ifi.in2000.team4.data.weather.repository

import android.util.Log
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.TextForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource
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

interface TextForecastRepository {
    suspend fun getForecastForNext24Hours(
    location: Coordinates,
    referenceTime: Instant
    ): List<TextForecast>
}

class DayTextForecastRepository @Inject constructor(
    private val dataSource: WeatherDatasource
): TextForecastRepository {
    override suspend fun getForecastForNext24Hours(
        location: Coordinates,
        referenceTime: Instant
    ): List<TextForecast> {
        val response = try {
            dataSource.fetchTextForecast()
        } catch (e: Exception) {
            Log.e("DayTextForecast", "Fetch error", e)
            return emptyList()
        }

        val localZone = ZoneId.systemDefault()
        val todayDate = referenceTime.atZone(localZone).toLocalDate()
        val tomorrowDate = todayDate.plusDays(1)

        // EXPAND THE WINDOW:
        // We ensure the window stays open until the very end of tomorrow.
        // This guarantees tomorrow's forecast isn't cut off if checked right after midnight.
        val endOfWindow = tomorrowDate.plusDays(1).atStartOfDay(localZone).toInstant()

        val areaForecasts = mutableMapOf<String, MutableList<Pair<LocalDate, String>>>()
        val pt = Point.fromLngLat(location.longitude, location.latitude)

        for (feature in response.features) {
            val props = feature.properties
            val areaName = props.area ?: props.name ?: continue
            val bodyText = props.text ?: continue

            val interval = feature.forecastWhen?.interval ?: continue
            val startTimeStr = interval.getOrNull(0) ?: continue
            val endTimeStr = interval.getOrNull(1)

            // 1. MAPLIBRE GEOGRAPHY CHECK
            var isInside = false
            try {
                val geomType = feature.geometry.jsonObject["type"]?.jsonPrimitive?.content
                val geomStr = feature.geometry.toString()

                isInside = when (geomType) {
                    "Polygon" -> TurfJoins.inside(pt, Polygon.fromJson(geomStr))
                    "MultiPolygon" -> MultiPolygon.fromJson(geomStr).polygons()
                        .any { TurfJoins.inside(pt, it) }

                    else -> false
                }
            } catch (e: Exception) {
                Log.e("DayTextForecast", "Geometry error", e)
            }

            if (!isInside) continue

            // 2. TIME WINDOW CHECK
            try {
                val start = Instant.parse(startTimeStr)
                val end = endTimeStr?.let { Instant.parse(it) }

                // Overlap check: Starts before tomorrow ends, and hasn't expired yet
                if (start.isBefore(endOfWindow) && (end == null || end.isAfter(referenceTime))) {
                    val startDate = start.atZone(localZone).toLocalDate()
                    areaForecasts.getOrPut(areaName) { mutableListOf() }.add(startDate to bodyText)
                }
            } catch (e: Exception) {
                Log.e("DayTextForecast", "Time parsing failed: $startTimeStr", e)
            }
        }

        // 3. FORMAT DOMAIN MODEL
        val validForecasts = mutableListOf<TextForecast>()

        for ((area, forecasts) in areaForecasts) {

            // "Today" text might have officially started yesterday evening (e.g. 18:00)
            // if we are checking right after midnight. So we take the latest available forecast that is <= todayDate.
            val todayText = forecasts
                .filter { !it.first.isAfter(todayDate) }
                .maxByOrNull { it.first }?.second

            // "Tomorrow" text specifically starts on tomorrowDate
            val tomorrowText = forecasts
                .firstOrNull { it.first == tomorrowDate }?.second

            if (todayText != null || tomorrowText != null) {
                val combinedText = buildString {
                    if (todayText != null) append("For i dag: $todayText")
                    if (todayText != null && tomorrowText != null) append("\n\n")
                    if (tomorrowText != null) append("Fra i morgen: $tomorrowText")
                }

                validForecasts.add(
                    TextForecast(
                        title = "Værvarsel for $area",
                        text = combinedText,
                        valid = Timespan("N/A", "N/A")
                    )
                )
            }
        }

        return validForecasts
    }
}