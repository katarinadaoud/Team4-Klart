package no.uio.ifi.in2000.team4.data.alerts

import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.Alerts
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import org.maplibre.geojson.MultiPolygon
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import org.maplibre.turf.TurfJoins
import javax.inject.Inject

class AlertsRepository @Inject constructor() {
    private val klartDatasource = KlartDatasource()

    suspend fun getAlerts(): Alerts {
        return klartDatasource.getAlerts()
    }

    // Same thing as we do with textalerts
    suspend fun getAlertsForLocation(location: Coordinates): List<WeatherAlert> {
        val alertsResponse = getAlerts()
        val point = Point.fromLngLat(location.longitude, location.latitude)

        val activeAlertsAtLocation = mutableListOf<WeatherAlert>()

        for (alert in alertsResponse.alerts) {
            for (area in alert.areas) {
                for (id in area.ids) {
                    val geometry = alertsResponse.areas[id]?.geometry() ?: continue

                    val polygons = when (geometry) {
                        is Polygon -> listOf(geometry)
                        is MultiPolygon -> geometry.polygons()
                        else -> continue
                    }

                    if (polygons.any { TurfJoins.inside(point, it) }) {
                        activeAlertsAtLocation.add(alert)
                    }
                }
            }
        }

        return activeAlertsAtLocation.distinctBy { it.identifier }
    }
}
