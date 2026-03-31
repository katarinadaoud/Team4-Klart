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
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.android.geometry.LatLng
import org.maplibre.geojson.FeatureCollection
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

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var animationJob: Job? = null

    init {
        generateTimeSteps()
        fetchAlerts()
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
        feature.addStringProperty("color", alert.type.color)
        feature.addStringProperty("title", alert.title)
        feature.addNumberProperty("levelCode", alert.level.code)

        feature
    }

    return FeatureCollection.fromFeatures(features).toJson()
}
