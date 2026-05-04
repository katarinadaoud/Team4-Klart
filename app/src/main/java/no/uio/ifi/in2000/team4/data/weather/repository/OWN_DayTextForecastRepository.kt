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

class OWN_DayTextForecastRepository @Inject constructor(
    private val dataSource: TextForecastDataSource,
) {

    suspend fun getForecastForNext24Hours(
        location: Coordinates,
        referenceTime: Instant
    ): List<TextForecast> {
        val response = forecastResponse() ?: return emptyList()

        val localZone = ZoneId.systemDefault()
        val (todayDate, tomorrowDate, endOfWindow) = computeTimeandDate(referenceTime, localZone)
        val point = Point.fromLngLat(location.longitude, location.latitude)

        val areaForecasts = buildAreaForecasts(
            response = response,
            point = point,
            referenceTime = referenceTime,
            localZone = localZone,
            endOfWindow = endOfWindow
        )

        return buildTextForecasts(
            areaForecasts = areaForecasts,
            todayDate = todayDate,
            tomorrowDate = tomorrowDate
        )
    }

    private suspend fun forecastResponse(): TextForecastResponseDto? {
        return try {
            dataSource.getTextForecast()
        } catch (e: Exception) {
            Log.e("DayTextForecast", "Fetch error", e)
            e.printStackTrace()
            null
        }
    }

    private fun computeTimeandDate(
        referenceTime: Instant,
        localZone: ZoneId
    ): Triple<LocalDate, LocalDate, Instant> {
        val todayDate = referenceTime.atZone(localZone).toLocalDate()
        val tomorrowDate = todayDate.plusDays(1)
        val endOfWindow = tomorrowDate
            .plusDays(1)
            .atStartOfDay(localZone)
            .toInstant()

        return Triple(todayDate, tomorrowDate, endOfWindow)
    }

    private fun buildAreaForecasts(
        response: TextForecastResponseDto,
        point: Point,
        referenceTime: Instant,
        localZone: ZoneId,
        endOfWindow: Instant
    ): Map<String, List<Pair<LocalDate, String>>> {
        val areaForecasts = mutableMapOf<String, MutableList<Pair<LocalDate, String>>>()

        for (feature in response.features) {
            val props = feature.properties

            val areaName = props.area ?: props.name ?: continue
            val bodyText = props.text ?: continue

            val interval = feature.forecastWhen?.interval ?: continue
            val startTimeStr = interval.getOrNull(0) ?: continue
            val endTimeStr = interval.getOrNull(1)

            if (!isLocationInsidePolygon(feature, point)) continue

            val startInstant = parseInstantOrNull(startTimeStr) ?: continue
            val endInstant = endTimeStr?.let(::parseInstantOrNull)

            if (!isWithinTimeWindow(startInstant, endInstant, referenceTime, endOfWindow)) continue

            val startDate = startInstant.atZone(localZone).toLocalDate()
            areaForecasts
                .getOrPut(areaName) { mutableListOf() }
                .add(startDate to bodyText)
        }

        return areaForecasts
    }

    private fun isLocationInsidePolygon(
        feature: TextForecastFeatureDto,
        point: Point
    ): Boolean {
        return try {
            val geomType = feature.geometry
                .jsonObject["type"]
                ?.jsonPrimitive
                ?.content

            val geomStr = feature.geometry.toString()

            when (geomType) {
                "Polygon" -> TurfJoins.inside(point, Polygon.fromJson(geomStr))
                "MultiPolygon" -> {
                    MultiPolygon.fromJson(geomStr)
                        .polygons()
                        .any { polygon -> TurfJoins.inside(point, polygon) }
                }

                else -> false
            }
        } catch (e: Exception) {
            Log.e("DayTextForecast", "Geometry error", e)
            false
        }
    }

    private fun parseInstantOrNull(raw: String): Instant? {
        return try {
            Instant.parse(raw)
        } catch (e: Exception) {
            Log.e("DayTextForecast", "Time parsing failed: $raw", e)
            null
        }
    }

    private fun isWithinTimeWindow(
        start: Instant,
        end: Instant?,
        referenceTime: Instant,
        endOfWindow: Instant
    ): Boolean {
        val startsBeforeWindowEnd = start.isBefore(endOfWindow)
        val notExpired = end == null || end.isAfter(referenceTime)
        return startsBeforeWindowEnd && notExpired
    }

    private fun buildTextForecasts(
        areaForecasts: Map<String, List<Pair<LocalDate, String>>>,
        todayDate: LocalDate,
        tomorrowDate: LocalDate
    ): List<TextForecast> {
        val result = mutableListOf<TextForecast>()

        for ((area, forecasts) in areaForecasts) {
            val todayText = forecasts
                .filter { (date, _) -> !date.isAfter(todayDate) }
                .maxByOrNull { (date, _) -> date }
                ?.second

            val tomorrowText = forecasts
                .firstOrNull { (date, _) -> date == tomorrowDate }
                ?.second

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
                    valid = Timespan("N/A", "N/A")
                )
            )
        }

        return result
    }
}
/* What I'd like to do below here
 */


// The public function that should be used. Requires the chain from OWN DTO and model
//
//    suspend fun textForecastsForLocation(
//        location: Coordinates,
//    ): List<TextForecast> {
//        val bundle = getBundle()
//        val point = location.toPoint()
//        return bundle.forecasts.filter { it.coversPoint(point) }
//    }

// private suspend fun getBundle(): TextForecastBundle {
//   val response = dataSource.getTextForecast()
// return response.toBundle()
//}

// private fun TextForecastResponseDto.toBundle(): TextForecastBundle =
// TextForecastBundle(
//   language = lang,
// publishedAt = lastChange?.let(::parseInstantOrNull),
// forecasts = features.mapNotNull { it.toForecastOrNull() },
// )

//    private fun TextForecastFeatureDto.toForecastOrNull(): TextForecast? {
//        val areaLabel = properties.area ?: return null
//        val title = properties.title ?: return null
//        val body = properties.text ?: return null
//
//        val rawInterval = forecastWhen?.interval ?: return null
//        val startStr = rawInterval.getOrNull(0) ?: return null
//        val endStr = rawInterval.getOrNull(1) ?: return null
//        val start = parseInstantOrNull(startStr) ?: return null
//        val end = parseInstantOrNull(endStr) ?: return null
//
//        return TextForecast(
//            areaLabel = areaLabel,
//            title = title,
//            body = body,
//            interval = start..end,
//            polygon = geometry,
//        )
//    }

//    /** Point-in-polygon check using MapLibre/Turf. */
//    private fun TextForecast.coversPoint(point: Point): Boolean = try {
//        val type = polygon.jsonObject["type"]?.jsonPrimitive?.content
//        val json = polygon.toString()
//        when (type) {
//            "Polygon" -> TurfJoins.inside(point, Polygon.fromJson(json))
//            "MultiPolygon" -> MultiPolygon.fromJson(json).polygons()
//                .any { TurfJoins.inside(point, it) }
//
//            else -> false
//        }
//    } catch (e: Exception) {
//        Log.e("TextForecast", "Geometry error for $areaLabel", e)
//        false
//    }
//
//    private fun Coordinates.toPoint(): Point = Point.fromLngLat(longitude, latitude)
//
//    private fun parseInstantOrNull(raw: String): Instant? = try {
//        Instant.parse(raw)
//    } catch (e: Exception) {
//        Log.e("TextForecast", "Time parse failed: $raw", e)
//        null
//    }
//}
//
//data class DayAreaTextForecast(
//    val areaLabel: String,
//    val title: String,
//    val combinedBody: String,
//)