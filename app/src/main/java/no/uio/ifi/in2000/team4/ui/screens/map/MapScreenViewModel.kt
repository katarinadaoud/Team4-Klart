package no.uio.ifi.in2000.team4.ui.screens.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.android.geometry.LatLng
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private const val ANIMATION_STEP_COUNT = 12
private const val ANIMATION_INTERVAL_MS = 1000L

data class MapUiState(
    val center: LatLng = OSLO,
    val zoom: Double = 5.0,
    val activeLayer: WmsLayer = WmsLayer.PRECIPITATION,
    val timeSteps: List<String> = emptyList(),
    val currentTimeIndex: Int = 0,
    val isPlaying: Boolean = false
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
}

class MapScreenViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var animationJob: Job? = null

    init {
        generateTimeSteps()
    }

    fun updateCenter(center: LatLng) {
        _uiState.value = _uiState.value.copy(center = center)
    }

    fun updateZoom(zoom: Double) {
        _uiState.value = _uiState.value.copy(zoom = zoom)
    }

    fun selectLayer(layer: WmsLayer) {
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
