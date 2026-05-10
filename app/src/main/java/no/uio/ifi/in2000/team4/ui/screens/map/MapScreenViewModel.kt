package no.uio.ifi.in2000.team4.ui.screens.map

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.R
import dagger.hilt.android.lifecycle.HiltViewModel
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.Alerts
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepository
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherAnimation
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherShaderDatasource
import no.uio.ifi.in2000.team4.data.weather.model.ForecastTimeStep
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.MultiPolygon
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import org.maplibre.turf.TurfJoins
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

private const val ANIMATION_STEP_COUNT = 12
const val ANIMATION_INTERVAL_MS = 1500L

/**
 * All available map layers: WMS weather overlays and the farevarsler polygon layer.
 */
enum class MapLayer(@StringRes val labelRes: Int) {
    PRECIPITATION(R.string.map_layer_precipitation),
    TEMPERATURE(R.string.map_layer_temperature),
    WIND(R.string.map_layer_wind),
    FAREVARSLER(R.string.map_layer_alerts),
}

data class MapUiState(
    val center: Coordinates = OSLO,
    val zoom: Double = 8.0,
    val activeLayer: MapLayer = MapLayer.PRECIPITATION,
    val timeSteps: List<String> = emptyList(),
    val currentTimeIndex: Int = 0,
    val isPlaying: Boolean = false,
    val alertsGeoJson: String? = null,
    val alerts: Alerts = Alerts(alerts = emptyList(), areas = emptyMap()),
    val selectedAlert: WeatherAlert? = null,
    val searchQuery: String = "",
    val searchResults: List<Place> = emptyList(),
    val selectedPlace: Place? = null,
    val placeWeather: ForecastTimeStep? = null,
    val placeAlerts: List<WeatherAlert> = emptyList(),
    val isSearching: Boolean = false,
    val weatherAnimation: WeatherAnimation? = null,
) {
    val currentTime: String?
        get() = timeSteps.getOrNull(currentTimeIndex)

    val currentTimeLabel: String
        get() {
            val iso = currentTime ?: return ""
            
            val local = Instant.parse(iso).atZone(ZoneId.systemDefault())
            return local.format(DateTimeFormatter.ofPattern("HH:mm"))
        }

    val showAlerts: Boolean
        get() = activeLayer == MapLayer.FAREVARSLER

    val wmsLayer: WmsLayer?
        get() = when (activeLayer) {
            MapLayer.PRECIPITATION -> WmsLayer.PRECIPITATION
            MapLayer.TEMPERATURE -> WmsLayer.TEMPERATURE
            MapLayer.WIND -> WmsLayer.WIND
            MapLayer.FAREVARSLER -> null
        }
}

@HiltViewModel
class MapScreenViewModel @Inject constructor(
    private val alertsRepository: AlertsRepository,
    private val locationRepository: LocationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var textureJob: Job? = null

    private val defaultPlace = Place(
        type = "city",
        name = "Oslo",
        city = "Oslo",
        country = "Norge",
        countryCode = "NO",
        coordinates = OSLO,
    )

    init {
        generateTimeSteps()
        fetchAlerts()
        selectPlace(defaultPlace)
        fetchWeatherAnimation()
    }

    private fun fetchAlerts() {
        viewModelScope.launch {
            try {
                val alerts = alertsRepository.getAlerts()
                val geoJson = buildAlertsGeoJson(alerts)

                _uiState.value = _uiState.value.copy(
                    alertsGeoJson = geoJson,
                    alerts = alerts,
                )
            } catch (e: Exception) {
                Log.e("MapScreenViewModel", "Failed to fetch alerts", e)
            }
        }
    }

    fun selectAlert(alertId: String) {
        val alert = _uiState.value.alerts.alerts.find { it.identifier == alertId }
        _uiState.value = _uiState.value.copy(selectedAlert = alert)
    }

    fun dismissAlert() {
        _uiState.value = _uiState.value.copy(selectedAlert = null)
    }

    fun updateCenter(center: Coordinates) {
        _uiState.value = _uiState.value.copy(center = center)
    }

    fun updateZoom(zoom: Double) {
        _uiState.value = _uiState.value.copy(zoom = zoom)
    }

    fun selectLayer(layer: MapLayer) {
        _uiState.value = _uiState.value.copy(activeLayer = layer)
        fetchWeatherAnimation()
    }

    /**
     * Downloads all animation frames once, then stores them in state.
     * Frame cycling (play/pause/seek) only changes [MapUiState.currentTimeIndex]
     * — it never re-fetches.  The MapScreen observes the index and uploads the
     * matching frame to the GPU.
     *
     * Only precipitation uses the custom shader pipeline (greyscale + blur +
     * color ramp).  Temperature and wind use MapLibre's native RasterLayer
     * with Victoria WMS tiles — no shader involved.
     */
    private fun fetchWeatherAnimation() {
        textureJob?.cancel()

        val state = _uiState.value

        // Only precipitation uses the custom shader pipeline
        if (state.activeLayer != MapLayer.PRECIPITATION) {
            _uiState.update { it.copy(weatherAnimation = null, currentTimeIndex = 0) }
            generateTimeSteps()
            return
        }

        textureJob = viewModelScope.launch {
            try {
                val animation = WeatherShaderDatasource.fetch("precipitation")
                val frameTimes = animation.frames.map { it.time }
                _uiState.value = _uiState.value.copy(
                    weatherAnimation = animation,
                    timeSteps = frameTimes,
                    currentTimeIndex = 0,
                )
            } catch (e: Exception) {
                Log.e("MapScreenViewModel", "Failed to load weather animation", e)
            }
        }
    }

    private var searchJob: Job? = null

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)

        searchJob?.cancel()
        if (query.length < 2) {
            _uiState.value = _uiState.value.copy(searchResults = emptyList())
            return
        }

        searchJob = viewModelScope.launch {
            delay(300) // debounce
            try {
                _uiState.value = _uiState.value.copy(isSearching = true)
                val places = locationRepository.searchLocations(query)
                _uiState.value = _uiState.value.copy(
                    searchResults = places.take(5),
                    isSearching = false,
                )
            } catch (e: Exception) {
                Log.e("MapScreenViewModel", "Search failed", e)
                _uiState.value = _uiState.value.copy(isSearching = false)
            }
        }
    }

    /**
     * Long-press handler: reverse-geocodes [coords] to a [Place] and shows the
     * weather card for it. If reverse geocoding fails or returns nothing, fall
     * back to a synthetic place so the user still sees temperature/wind for
     * the tapped point — the geocoder occasionally has gaps over water and
     * sparsely populated areas.
     */
    fun selectPlaceAt(coords: Coordinates) {
        viewModelScope.launch {
            val resolved = runCatching { locationRepository.reverseGeocode(coords) }
                .getOrNull()
            val place = resolved?.copy(coordinates = coords) ?: Place(
                type = "point",
                name = null,
                city = null,
                country = null,
                countryCode = null,
                coordinates = coords,
            )
            selectPlace(place)
        }
    }

    fun selectPlace(place: Place) {
        val matchingAlerts = findAlertsAtPoint(
            _uiState.value.alerts,
            place.coordinates,
        )

        _uiState.value = _uiState.value.copy(
            selectedPlace = place,
            searchQuery = place.name ?: "",
            searchResults = emptyList(),
            center = place.coordinates,
            zoom = 8.0,
            placeAlerts = matchingAlerts,
        )
    }

    fun dismissPlace() {
        _uiState.value = _uiState.value.copy(
            selectedPlace = null,
            placeWeather = null,
            placeAlerts = emptyList(),
            searchQuery = "",
        )
    }

    fun togglePlayback() {
        val state = _uiState.value
        if (state.isPlaying) {
            pause()
        } else {
            play()
        }
    }

    fun seekTo(index: Int) {
        _uiState.update { state ->
            val clamped = index.coerceIn(0, state.timeSteps.lastIndex.coerceAtLeast(0))
            state.copy(currentTimeIndex = clamped)
        }
    }

    fun play() {
        _uiState.update { it.copy(isPlaying = true) }
    }

    fun pause() {
        _uiState.update { it.copy(isPlaying = false) }
    }

    private fun generateTimeSteps() {
        val now = Instant.now().truncatedTo(ChronoUnit.HOURS)
        val steps = (0 until ANIMATION_STEP_COUNT).map { i ->
            now.plus(i.toLong(), ChronoUnit.HOURS).toString()
        }
        _uiState.value = _uiState.value.copy(timeSteps = steps)
    }
}

/**
 * Builds a GeoJSON FeatureCollection string from [alerts] that MapLibre
 * can render. Each feature carries `color` and `title` properties so
 * the fill layer can be styled per awareness type.
 */
private fun buildAlertsGeoJson(alerts: Alerts): String {
    val allFeatures = alerts.alerts.flatMap { alert ->
        alert.areas.flatMap { area ->
            area.ids.map {
                val feature = alerts.areas[it] ?: throw Error("Invariant")

                // Add styling properties to the existing Feature
                feature.addStringProperty("alertId", alert.identifier)
                feature.addStringProperty("color", alert.level.color)
                feature.addStringProperty("title", alert.title.short)
                feature.addNumberProperty("levelCode", alert.level.code)

                feature
            }
        }
    }

    return FeatureCollection.fromFeatures(allFeatures).toJson()
}

/**
 * Finds alerts whose polygon contains [point]. Uses MapLibre Turf for the
 * point-in-polygon test. Previously this also returned alerts within 50 km of
 * the point, but that produced surprising matches — e.g. a forest-fire alert
 * for "Deler av Sør- og Østlandet" turned up for clicks well outside the
 * polygon's actual coverage. If we ever need a small buffer for boundary
 * cases, prefer Turf's `pointToLineDistance` against the polygon outline
 * (more accurate than `min(vertex distance)`) and a tight radius (≤5 km).
 */
private fun findAlertsAtPoint(alerts: Alerts, point: Coordinates): List<WeatherAlert> {
    val p = Point.fromLngLat(point.longitude, point.latitude)
    val inside = mutableListOf<WeatherAlert>()

    for (alert in alerts.alerts) {
        for (area in alert.areas) {
            for (id in area.ids) {
                val geometry = alerts.areas[id]?.geometry() ?: continue

                val polygons = when (geometry) {
                    is Polygon -> listOf(geometry)
                    is MultiPolygon -> geometry.polygons()
                    else -> continue
                }
                if (polygons.any { TurfJoins.inside(p, it) }) {
                    inside.add(alert)
                }
            }
        }
    }

    return inside
}