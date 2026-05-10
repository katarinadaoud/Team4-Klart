package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.Location
import no.uio.ifi.in2000.team4.data.location.LocationRepository
import javax.inject.Inject

data class HomeUiState(
    val locationName: String? = null,
)

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            locationRepository.locationFlow.collectLatest { location ->
                _uiState.update { it.copy(locationName = location.name.ifBlank { null }) }
            }
        }
    }

    fun setLocation(location: Location) {
        viewModelScope.launch {
            locationRepository.setLocation(location)
        }
    }
}
