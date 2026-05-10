package no.uio.ifi.in2000.team4.ui.widgets.weather.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.data.location.LocationRepository
import no.uio.ifi.in2000.team4.data.query.QueryState
import javax.inject.Inject

data class AlertsWidgetUiState(
    val alerts: List<WeatherAlert> = emptyList(),
    val query: QueryState<List<WeatherAlert>> = QueryState.Loading,
)

@HiltViewModel
class AlertsWidgetViewModel @Inject constructor(
    private val alertsRepository: AlertsRepository,
    private val locationRepository: LocationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AlertsWidgetUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            locationRepository.locationFlow
                .distinctUntilChanged()
                .collectLatest { location ->
                    _uiState.update { it.copy(query = QueryState.Loading) }
                    val state = try {
                        QueryState.Success(alertsRepository.getAlertsForLocation(location.coordinates))
                    } catch (e: Exception) {
                        QueryState.Error(e)
                    }
                    _uiState.update {
                        it.copy(
                            query = state,
                            alerts = if (state is QueryState.Success) state.data else it.alerts,
                        )
                    }
                }
        }
    }
}
