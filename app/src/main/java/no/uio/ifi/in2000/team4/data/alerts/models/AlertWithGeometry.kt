package no.uio.ifi.in2000.team4.data.alerts.models

import no.uio.ifi.in2000.team4.data.alerts.models.dtos.GeoJsonGeometry

/**
 * Pairs a [WeatherAlert] with the GeoJSON geometry from the
 * Meteoalarm FeatureCollection so it can be rendered on a map.
 */
data class AlertWithGeometry(
    val alert: WeatherAlert,
    val geometry: GeoJsonGeometry?,
)
