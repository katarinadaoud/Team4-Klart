package no.uio.ifi.in2000.team4.ui.screens.map

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCode
import no.uio.ifi.in2000.team4.data.alerts.models.WeatherAlert
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepository
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.android.geometry.LatLng
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private const val ANIMATION_STEP_COUNT = 12
private const val ANIMATION_INTERVAL_MS = 1000L

/**
 * All available map layers: WMS weather overlays and the farevarsler polygon layer.
 */
enum class MapLayer(val displayName: String) {
    PRECIPITATION("Nedbør"),
    TEMPERATURE("Temperatur"),
    WIND("Vind"),
    FAREVARSLER("Farevarsler"),
}

data class MapUiState(
    val center: LatLng = OSLO,
    val zoom: Double = 5.0,
    val activeLayer: MapLayer = MapLayer.PRECIPITATION,
    val timeSteps: List<String> = emptyList(),
    val currentTimeIndex: Int = 0,
    val isPlaying: Boolean = false,
    val alertsGeoJson: String? = null,
    val alerts: Map<String, WeatherAlert> = emptyMap(),
    val selectedAlert: WeatherAlert? = null,
    val searchQuery: String = "",
    val searchResults: List<Place> = emptyList(),
    val selectedPlace: Place? = null,
    val placeWeather: WeatherDataPoint? = null,
    val placeAlerts: List<WeatherAlert> = emptyList(),
    val isSearching: Boolean = false,
) {
    val currentTime: String?
        get() = timeSteps.getOrNull(currentTimeIndex)

    val currentTimeLabel: String
        get() {
            val iso = currentTime ?: return ""
            val instant = Instant.parse(iso)
            val local = instant.atZone(ZoneOffset.systemDefault())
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

class MapScreenViewModel : ViewModel() {

    private val alertsRepository = AlertsRepository()
    private val locationRepository = LocationRepository()
    private val weatherRepository = WeatherRepository()

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var animationJob: Job? = null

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
    }

    private fun fetchAlerts() {
        viewModelScope.launch {
            try {
                val alerts = alertsRepository.getAlerts(CountryCode.NORWAY)
                val geoJson = buildAlertsGeoJson(alerts)
                val alertsById = alerts.associateBy { it.id }
                _uiState.value = _uiState.value.copy(
                    alertsGeoJson = geoJson,
                    alerts = alertsById,
                )
            } catch (e: Exception) {
                Log.e("MapScreenViewModel", "Failed to fetch alerts", e)
            }
        }
    }

    fun selectAlert(alertId: String) {
        val alert = _uiState.value.alerts[alertId] ?: return
        _uiState.value = _uiState.value.copy(selectedAlert = alert)
    }

    fun dismissAlert() {
        _uiState.value = _uiState.value.copy(selectedAlert = null)
    }

    fun updateCenter(center: LatLng) {
        _uiState.value = _uiState.value.copy(center = center)
    }

    fun updateZoom(zoom: Double) {
        _uiState.value = _uiState.value.copy(zoom = zoom)
    }

    fun selectLayer(layer: MapLayer) {
        _uiState.value = _uiState.value.copy(activeLayer = layer)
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

    fun selectPlace(place: Place) {
        val matchingAlerts = findAlertsAtPoint(
            _uiState.value.alerts.values.toList(),
            place.coordinates,
        )

        _uiState.value = _uiState.value.copy(
            selectedPlace = place,
            searchQuery = place.name ?: "",
            searchResults = emptyList(),
            center = place.coordinates,
            zoom = 12.0,
            placeAlerts = matchingAlerts,
        )

        viewModelScope.launch {
            try {
                val weather = weatherRepository.getCurrentWeather(place.coordinates)
                _uiState.value = _uiState.value.copy(placeWeather = weather)
            } catch (e: Exception) {
                Log.e("MapScreenViewModel", "Failed to fetch weather for place", e)
            }
        }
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
        val state = _uiState.value
        val clamped = index.coerceIn(0, state.timeSteps.lastIndex.coerceAtLeast(0))
        _uiState.value = state.copy(currentTimeIndex = clamped)
    }

    fun play() {
        _uiState.value = _uiState.value.copy(isPlaying = true)
        animationJob?.cancel()
        animationJob = viewModelScope.launch {
            while (true) {
                delay(ANIMATION_INTERVAL_MS)
                val state = _uiState.value
                if (!state.isPlaying || state.timeSteps.isEmpty()) break
                val nextIndex = (state.currentTimeIndex + 1) % state.timeSteps.size
                _uiState.value = state.copy(currentTimeIndex = nextIndex)
            }
        }
    }

    fun pause() {
        animationJob?.cancel()
        _uiState.value = _uiState.value.copy(isPlaying = false)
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
private fun buildAlertsGeoJson(alerts: List<WeatherAlert>): String {
    val features = alerts.map { alert ->
        val feature = alert.area

        // Add styling properties to the existing Feature
        feature.addStringProperty("alertId", alert.id)
        feature.addStringProperty("color", alert.level.color)
        feature.addStringProperty("title", alert.title)
        feature.addNumberProperty("levelCode", alert.level.code)

        feature
    }

    return FeatureCollection.fromFeatures(features).toJson()
}

private const val NEARBY_RADIUS_KM = 50.0

/**
 * Finds alerts relevant to [point]: first those whose polygon contains
 * the point, then nearby alerts within [NEARBY_RADIUS_KM] km.
 */
private fun findAlertsAtPoint(alerts: List<WeatherAlert>, point: LatLng): List<WeatherAlert> {
    val inside = mutableListOf<WeatherAlert>()
    val nearby = mutableListOf<WeatherAlert>()

    for (alert in alerts) {
        val geometry = alert.area.geometry() ?: continue
        if (geometry !is Polygon) continue
        val ring = geometry.coordinates().firstOrNull() ?: continue

        if (pointInRing(point.longitude, point.latitude, ring)) {
            inside.add(alert)
        } else if (minDistanceToRingKm(point, ring) < NEARBY_RADIUS_KM) {
            nearby.add(alert)
        }
    }

    return inside + nearby
}

private fun pointInRing(px: Double, py: Double, ring: List<Point>): Boolean {
    var inside = false
    var j = ring.size - 1
    for (i in ring.indices) {
        val xi = ring[i].longitude()
        val yi = ring[i].latitude()
        val xj = ring[j].longitude()
        val yj = ring[j].latitude()

        if ((yi > py) != (yj > py) &&
            px < (xj - xi) * (py - yi) / (yj - yi) + xi
        ) {
            inside = !inside
        }
        j = i
    }
    return inside
}

/**
 * Approximate minimum distance in km from [point] to any vertex
 * in [ring] using the Haversine formula.
 */
private fun minDistanceToRingKm(point: LatLng, ring: List<Point>): Double {
    return ring.minOf { vertex ->
        haversineKm(
            point.latitude, point.longitude,
            vertex.latitude(), vertex.longitude(),
        )
    }
}

private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
    return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
}
