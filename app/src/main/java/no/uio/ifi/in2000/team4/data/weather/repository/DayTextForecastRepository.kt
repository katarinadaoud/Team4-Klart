package no.uio.ifi.in2000.team4.data.weather.repository

import no.uio.ifi.in2000.team4.data.network.PermissiveJson
import no.uio.ifi.in2000.team4.data.weather.datasource.TextForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastPropertiesDto
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import no.uio.ifi.in2000.team4.data.weather.model.Timespan
import org.maplibre.android.geometry.LatLng
import org.maplibre.geojson.Feature
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import org.maplibre.turf.TurfJoins
import java.time.Duration
import java.time.Instant

class DayTextForecastRepository(
    private val dataSource: TextForecastDataSource = TextForecastDataSource()
) {
    suspend fun getForecastForNext24Hours(
        location: LatLng,
        referenceTime: Instant // Passed from UI State
    ): List<TextForecast> {
        val rawData = dataSource.getTextForecast()
        val endOfWindow = referenceTime.plus(Duration.ofHours(24))

        // 1. Filter spatially and temporally
        return rawData.features()?.mapNotNull { feature ->
            val props = feature.toTextForecastProperties() ?: return@mapNotNull null
            val startTime = Instant.parse(props.forecastWhen.interval[0])

            // Only keep if it starts within our 24h window
            if (startTime.isAfter(endOfWindow)) return@mapNotNull null

            // Check if user is in the area
            val isInside = TurfJoins.inside(
                Point.fromLngLat(location.longitude, location.latitude),
                feature.geometry() as Polygon
            )

            if (isInside) {
                TextForecast(
                    title = props.title,
                    text = props.text,
                    valid = Timespan(
                        from = props.forecastWhen.interval[0],
                        to = props.forecastWhen.interval[1]
                    )
                )
            } else null
        }?.distinctBy { it.title } ?: emptyList()
    }
}

/**
 * Helper extension to convert raw GeoJSON properties into our DTO
 */
private fun Feature.toTextForecastProperties(): TextForecastPropertiesDto? {
    val props = this.properties() ?: return null
    return try {
        // MapLibre's properties().toString() returns a JSON string
        PermissiveJson.decodeFromString<TextForecastPropertiesDto>(props.toString())
    } catch (e: Exception) {
        null
    }
}