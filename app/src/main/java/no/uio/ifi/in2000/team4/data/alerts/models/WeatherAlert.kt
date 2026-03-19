package no.uio.ifi.in2000.team4.data.alerts.models

import no.uio.ifi.in2000.team4.data.alerts.models.dtos.CapArea
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.CapCategory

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

    // CapArea for now but once MapLibre is added
    // this can be switched to a custom type that
    // has areaName + arbitrary GeoJSON
    val areas: List<CapArea>
)