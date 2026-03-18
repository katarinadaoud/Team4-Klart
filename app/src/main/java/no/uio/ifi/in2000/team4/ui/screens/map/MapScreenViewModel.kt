package no.uio.ifi.in2000.team4.ui.screens.map

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MapUiState(
    val center: Coordinates = OSLO,
    val zoom: Double = 5.0,
    val activeLayer: WmsLayer = WmsLayer.PRECIPITATION
)

class MapScreenViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    fun updateCenter(coordinates: Coordinates) {
        _uiState.value = _uiState.value.copy(center = coordinates)
    }

    fun updateZoom(zoom: Double) {
        _uiState.value = _uiState.value.copy(zoom = zoom)
    }

    fun selectLayer(layer: WmsLayer) {
        _uiState.value = _uiState.value.copy(activeLayer = layer)
    }
}
