package no.uio.ifi.in2000.team4.ui.screens.map

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.R
import dagger.hilt.android.lifecycle.HiltViewModel
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.dtos.Alerts
import no.uio.ifi.in2000.team4.data.alerts.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.data.location.LocationRepository
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.map.WeatherAnimation
import no.uio.ifi.in2000.team4.data.map.MapShaderDatasource
import no.uio.ifi.in2000.team4.data.weather.useCase.GetLocationDetailUseCase
import no.uio.ifi.in2000.team4.data.weather.useCase.LocationDetail
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.geojson.FeatureCollection
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

private const val ANIMATION_STEP_COUNT = 12
const val ANIMATION_INTERVAL_MS = 1500L

enum class MapLayer(@StringRes val labelRes: Int) {
    PRECIPITATION(R.string.map_layer_precipitation),
    TEMPERATURE(R.string.map_layer_temperature),
    WIND(R.string.map_layer_wind),
    ALERTS(R.string.map_layer_alerts),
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
    val weatherAnimation: WeatherAnimation? = null,
    val tapCoordinates: Coordinates? = null,
    val tapDetail: LocationDetail = LocationDetail(
        place = QueryState.Loading,
        tenDay = QueryState.Loading,
    ),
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
        get() = activeLayer == MapLayer.ALERTS

    val wmsLayer: WmsLayer?
        get() = when (activeLayer) {
            MapLayer.PRECIPITATION -> WmsLayer.PRECIPITATION
            MapLayer.TEMPERATURE -> WmsLayer.TEMPERATURE
            MapLayer.WIND -> WmsLayer.WIND
            MapLayer.ALERTS -> null
        }
}

@HiltViewModel
class MapScreenViewModel @Inject constructor(
    private val alertsRepository: AlertsRepository,
    private val locationRepository: LocationRepository,
    private val getLocationDetail: GetLocationDetailUseCase,
    private val mapShaderDatasource: MapShaderDatasource
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var textureJob: Job? = null
    private var detailJob: Job? = null

    init {
        generateTimeSteps()
        fetchAlerts()
        fetchWeatherAnimation()
        viewModelScope.launch {
            locationRepository.locationFlow.collectLatest { location ->
                _uiState.update { it.copy(center = location.coordinates) }
            }
        }
    }

    private fun fetchAlerts() {
        viewModelScope.launch {
            try {
                val alerts = alertsRepository.getAlerts()
                val geoJson = buildAlertsGeoJson(alerts)
                _uiState.update {
                    it.copy(alertsGeoJson = geoJson, alerts = alerts)
                }
            } catch (e: Exception) {
                Log.e("MapScreenViewModel", "Failed to fetch alerts", e)
            }
        }
    }

    fun selectAlert(alertId: String) {
        val alert = _uiState.value.alerts.alerts.find { it.identifier == alertId }
        _uiState.update { it.copy(selectedAlert = alert) }
    }

    fun dismissAlert() {
        _uiState.update { it.copy(selectedAlert = null) }
    }

    fun onMapTap(coordinates: Coordinates) {
        detailJob?.cancel()
        val loading = LocationDetail(
            place = QueryState.Loading,
            tenDay = QueryState.Loading,
        )
        _uiState.update {
            it.copy(tapCoordinates = coordinates, tapDetail = loading)
        }

        detailJob = viewModelScope.launch {
            getLocationDetail(coordinates, viewModelScope).collectLatest { detail ->
                _uiState.update { it.copy(tapDetail = detail) }
            }
        }
    }

    fun dismissTap() {
        detailJob?.cancel()
        val loading = LocationDetail(
            place = QueryState.Loading,
            tenDay = QueryState.Loading,
        )
        _uiState.update { it.copy(tapCoordinates = null, tapDetail = loading) }
    }

    fun selectLayer(layer: MapLayer) {
        _uiState.update { it.copy(activeLayer = layer) }
        fetchWeatherAnimation()
    }

    private fun fetchWeatherAnimation() {
        textureJob?.cancel()

        val state = _uiState.value

        if (state.activeLayer != MapLayer.PRECIPITATION) {
            _uiState.update { it.copy(weatherAnimation = null, currentTimeIndex = 0) }
            generateTimeSteps()
            return
        }

        textureJob = viewModelScope.launch {
            try {
                val animation = mapShaderDatasource.fetch("precipitation")
                val frameTimes = animation.frames.map { it.time }
                _uiState.update {
                    it.copy(
                        weatherAnimation = animation,
                        timeSteps = frameTimes,
                        currentTimeIndex = 0,
                    )
                }
            } catch (e: Exception) {
                Log.e("MapScreenViewModel", "Failed to load weather animation", e)
            }
        }
    }

    fun togglePlayback() {
        if (_uiState.value.isPlaying) pause() else play()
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
        _uiState.update { it.copy(timeSteps = steps) }
    }
}

private fun buildAlertsGeoJson(alerts: Alerts): String {
    val allFeatures = alerts.alerts.flatMap { alert ->
        alert.areas.flatMap { area ->
            area.ids.map {
                val feature = alerts.areas[it] ?: throw Error("Invariant")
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
