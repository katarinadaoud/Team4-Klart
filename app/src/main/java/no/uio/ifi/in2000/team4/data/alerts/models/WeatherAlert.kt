package no.uio.ifi.in2000.team4.data.alerts.models

import no.uio.ifi.in2000.team4.data.alerts.models.dtos.CapArea
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.CapCategory
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.GeoJsonGeometry

data class Timespan(
    val from: String,
    val to: String,
)

data class WeatherAlert(
    val id: String,
    val sender: String,
    val sent: String,
    val effective: Timespan,

    val level: AwarenessLevel,
    val type: AwarenessType,
    val categories: List<CapCategory>,

    val title: String,
    val description: String?,
    val instructions: String?,
    val impacts: List<String>,
    val link: String?,

    val areas: List<CapArea>,
    val geometry: GeoJsonGeometry? = null,
)